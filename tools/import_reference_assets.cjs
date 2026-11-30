const fs = require('node:fs');
const path = require('node:path');
const zlib = require('node:zlib');
const { createHash } = require('node:crypto');

const ic2Path = process.argv[2];
const gt5Path = process.argv[3];
if (!ic2Path) throw new Error('Pass the supplied IC2 JAR as the first argument, and the legacy GT5 ZIP as second.');

const project = path.join(__dirname, '..');
const target = path.join(project, 'src/main/resources/assets/gtibdcrops');
const origins = [];
function openZip(file) {
    const zip = fs.readFileSync(file);
    const end = zip.lastIndexOf(Buffer.from([0x50, 0x4b, 0x05, 0x06]));
    if (end < 0) throw new Error('Incomplete archive: ' + file);
    let cursor = zip.readUInt32LE(end + 16);
    const count = zip.readUInt16LE(end + 10);
    const entries = new Map();
    for (let index = 0; index < count; index++) {
        if (zip.readUInt32LE(cursor) !== 0x02014b50) throw new Error('Invalid ZIP directory: ' + file);
        const nameLength = zip.readUInt16LE(cursor + 28);
        const name = zip.toString('utf8', cursor + 46, cursor + 46 + nameLength);
        entries.set(name, {
            method: zip.readUInt16LE(cursor + 10),
            compressed: zip.readUInt32LE(cursor + 20),
            length: zip.readUInt32LE(cursor + 24),
            start: zip.readUInt32LE(cursor + 42)
        });
        cursor += 46 + nameLength + zip.readUInt16LE(cursor + 30) + zip.readUInt16LE(cursor + 32);
    }
    return {
        entries,
        read(name) {
            const entry = entries.get(name);
            if (!entry) throw new Error('Missing ' + name);
            if (zip.readUInt32LE(entry.start) !== 0x04034b50) throw new Error('Invalid ZIP member: ' + name);
            const offset = entry.start + 30 + zip.readUInt16LE(entry.start + 26) + zip.readUInt16LE(entry.start + 28);
            const data = zip.subarray(offset, offset + entry.compressed);
            const payload = entry.method === 0 ? data : entry.method === 8 ? zlib.inflateRawSync(data) : null;
            if (!payload || payload.length !== entry.length) throw new Error('Invalid ZIP payload: ' + name);
            return payload;
        }
    };
}

function storeFile(origin, name, destination, raw, output = raw) {
    const file = path.join(target, destination);
    if (!file.startsWith(target + path.sep) || !/^[a-z0-9/._-]+$/.test(destination)) {
        throw new Error('Invalid resource path ' + destination);
    }
    fs.mkdirSync(path.dirname(file), { recursive: true });
    fs.writeFileSync(file, output);
    origins.push([origin, name, destination, createHash('sha256').update(raw).digest('hex')].join('\t'));
}

const ic2 = openZip(ic2Path);
const ic2Prefix = 'assets/ic2/';
const cropItems = /^(?:crop_stick|crop_seed_bag|cropnalyzer|weed|weed_ex_cell|weed_ex_bucket|fertilizer|hydration_cell|water_cell|weeding_trowel|grin_powder|bio_chaff|plant_ball|resin|scrap|empty_mug|cold_coffee_mug|dark_coffee_mug|coffee_mug|coffee_beans|coffee_powder|hops|terra_wart|bronze_hoe|electric_hoe|cropmatron|classic_cropmatron|crop_harvester)$/;
const selected = new Set();
function include(name) {
    if (selected.has(name) || name.endsWith('/')) return;
    selected.add(name);
    if (!name.endsWith('.json')) return;
    const data = ic2.read(name).toString('utf8');
    for (const match of data.matchAll(/"ic2:([a-z0-9/._-]+)"/g)) {
        const ref = match[1];
        for (const candidate of ['models/' + ref + '.json', 'textures/' + ref + '.png', 'textures/' + ref + '.png.mcmeta']) {
            if (ic2.entries.has(ic2Prefix + candidate)) include(ic2Prefix + candidate);
        }
    }
}
for (const name of ic2.entries.keys()) {
    if (!name.startsWith(ic2Prefix) || name.endsWith('/')) continue;
    const relative = name.slice(ic2Prefix.length);
    if (/^textures\/(?:blocks|items)\/crop\//.test(relative)
            || /^models\/block\/crop\//.test(relative)
            || /^blockstates\/(?:crop(?:matron|_stick|_harvester)?|classic_cropmatron|[a-z_]+_crop)\.json$/.test(relative)
            || /^textures\/gui\/(?:gui[_a-z]*(?:cropmatron|cropharvester|cropnalyzer)[_a-z]*|common)\.png$/.test(relative)
            || /^textures\/blocks\/machine\/resource\/.*crop.*\.png$/.test(relative)
            || /^textures\/blocks\/fluid\/weed_ex_.*\.png(?:\.mcmeta)?$/.test(relative)
            || relative.startsWith('models/item/') && cropItems.test(path.basename(relative, '.json'))) {
        include(name);
    }
}
for (const name of [...selected].sort()) {
    const relative = name.slice(ic2Prefix.length);
    const data = ic2.read(name);
    let output = data;
    if (relative.startsWith('models/') || relative.startsWith('blockstates/')) {
        const model = JSON.parse(data.toString('utf8').replaceAll('ic2:', 'gtibdcrops:'));
        if (relative.startsWith('models/block/crop/')) model.render_type = 'minecraft:cutout';
        if (relative.startsWith('blockstates/') && model.variants?.['age=0']) {
            const lastStage = Math.max(...Object.keys(model.variants).map(key => Number(key.slice('age='.length))));
            for (let age = lastStage + 1; age <= 7; age++) model.variants['age=' + age] = model.variants['age=' + lastStage];
        }
        output = Buffer.from(JSON.stringify(model, null, 2) + '\n');
    }
    storeFile('IC2 2.9.40+ex119', name, relative, data, output);
}

if (gt5Path) {
    const gt5 = openZip(gt5Path);
    const metaItemIds = [...gt5.entries.keys()].find(name => name.endsWith('/gregtech/common/items/IDMetaItem02.java'));
    const cropMetadata = new Set([...gt5.read(metaItemIds).toString('utf8')
        .matchAll(/Crop_Drop_\w+\((\d+)\)/g)].map(match => match[1]));
    const names = new Set();
    for (const name of gt5.entries.keys()) {
        const match = name.match(/\/src\/main\/resources\/assets\/([^/]+)\/(textures\/.+\.png(?:\.mcmeta)?)$/);
        if (!match) continue;
        const [, namespace, asset] = match;
        const metadata = asset.match(/\/gt\.metaitem\.02\/(\d+)\.png$/);
        const cropDrop = metadata && cropMetadata.has(metadata[1]);
        if (!cropDrop && !/\/crops?\/|crop[_ .-]|fertilizer|weedex|weed_ex|hydration|greenhouse|saltyroot/i.test(asset)) continue;
        const destination = 'textures/gt5/' + namespace.toLowerCase() + '/' + asset.slice('textures/'.length)
            .toLowerCase().replace(/[^a-z0-9/._-]/g, '_');
        if (names.has(destination)) throw new Error('Resource location collision: ' + destination);
        names.add(destination);
        storeFile('GT5-Unofficial 5.09.51.427', name, destination, gt5.read(name));
    }
}
fs.writeFileSync(path.join(project, 'reference/asset-origin.tsv'),
    'origin\tmember\ttarget\tsha256\n' + origins.join('\n') + '\n');
console.log('Imported ' + origins.length + ' resources.');
