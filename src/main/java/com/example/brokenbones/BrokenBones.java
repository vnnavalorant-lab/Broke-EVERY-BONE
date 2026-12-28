package com.example.brokenbones;

import net.minecraftforge.fml.common.Mod;

@Mod(BrokenBones.MODID)
public class BrokenBones {
    public static final String MODID = "brokenbones";

    public BrokenBones() {
        Network.register();
    }
}
