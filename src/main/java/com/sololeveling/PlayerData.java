package com.sololeveling;

public class PlayerData {
    public int level = 1, xp = 0, points = 0;
    public int str = 10, vit = 10, agi = 10, per = 10, intel = 10;
    public int mana = 100;
    public int questDay = -1, questDone = 0, qMoveBase = 0, qJumpBase = 0, qKills = 0, qPlay = 0;
    public int awakened = 0;
    public int gold = 0, stage = 0, stageProg = 0;
    public int sagaCh = 0, sagaStep = 0, sagaPlaced = 0, sagaX = 0, sagaZ = 0;
    public int kills = 0, bossKills = 0, dailyDone = 0, extracted = 0, title = 0, titleMask = 0;
    public int bType = 0, bProg = 0, bTarget = 0, sideStage = 0, sideProg = 0, bountiesDone = 0;

    public int need() {
        return 30 + level * 20 + level * level / 2;
    }

    public int rank() {
        return S.rankOf(level);
    }

    public int manaMax() {
        return 100 + (intel - 10) * 10;
    }

    public int shadowMax() {
        return 1 + level / 10 + Math.max(0, (intel - 10) / 25);
    }

    public int[] toArray() {
        return new int[]{level, xp, points, str, vit, agi, per, intel, mana,
                questDay, questDone, qMoveBase, qJumpBase, qKills, qPlay, awakened, gold, stage, stageProg,
                bType, bProg, bTarget, sideStage, sideProg, bountiesDone,
                kills, bossKills, dailyDone, extracted, title, titleMask,
                sagaCh, sagaStep, sagaPlaced, sagaX, sagaZ};
    }

    public static PlayerData fromArray(int[] a) {
        PlayerData d = new PlayerData();
        if (a.length < 16) return d;
        d.level = a[0]; d.xp = a[1]; d.points = a[2];
        d.str = a[3]; d.vit = a[4]; d.agi = a[5]; d.per = a[6]; d.intel = a[7];
        d.mana = a[8]; d.questDay = a[9]; d.questDone = a[10]; d.qMoveBase = a[11];
        d.qJumpBase = a[12]; d.qKills = a[13]; d.qPlay = a[14]; d.awakened = a[15];
        if (a.length >= 19) { d.gold = a[16]; d.stage = a[17]; d.stageProg = a[18]; }
        if (a.length >= 25) { d.bType = a[19]; d.bProg = a[20]; d.bTarget = a[21]; d.sideStage = a[22]; d.sideProg = a[23]; d.bountiesDone = a[24]; }
        if (a.length >= 31) { d.kills = a[25]; d.bossKills = a[26]; d.dailyDone = a[27]; d.extracted = a[28]; d.title = a[29]; d.titleMask = a[30]; }
        if (a.length >= 36) { d.sagaCh = a[31]; d.sagaStep = a[32]; d.sagaPlaced = a[33]; d.sagaX = a[34]; d.sagaZ = a[35]; }
        return d;
    }
}
