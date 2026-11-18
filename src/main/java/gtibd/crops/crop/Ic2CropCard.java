package gtibd.crops.crop;

public abstract class Ic2CropCard extends CropCard {
    protected Ic2CropCard(Ic2CropType type) {
        super("ic2", type.id(), type.maxAge());
    }

    @Override
    public String getDiscoveredBy() {
        return "IC2 Team";
    }
}
