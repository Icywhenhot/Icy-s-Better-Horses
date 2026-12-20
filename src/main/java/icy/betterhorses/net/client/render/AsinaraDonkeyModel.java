package icy.betterhorses.net.client.render;

import net.minecraft.client.model.geom.ModelPart;

public class AsinaraDonkeyModel extends DonkeyModel {

    private static final float REACH = 0.67F;

    public AsinaraDonkeyModel(ModelPart root) {
        super(root);
    }

    @Override
    protected float gaitReachScale(boolean front) {
        return REACH;
    }
}
