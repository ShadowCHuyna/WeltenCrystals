package com.sch.DB;

import com.sch.Crystals.Crystal;

public class GetCrystalsC {
    public Crystal crystal;
    public int position;
    public int count;
    public GetCrystalsC(Crystal crystal, int position, int count){
        this.crystal = crystal;
        this.position = position;
        this.count = count;
    }
}
