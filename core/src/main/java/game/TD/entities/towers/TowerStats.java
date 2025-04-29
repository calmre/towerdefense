package game.TD.entities.towers;

public class TowerStats {
    public float range,rangeUp;
    public float fireRate,frMult;
    public int damage,dmgUp;
    public int bulletHp,penUp;
    public int bulletCount;
    public int bombDamage;
    public float bombRadius;
    public int ricochet;
    public boolean canShootAir,canShootTank;

    public float spreadRadius;
    public float slowMult;
    public int poisonDmg;
    public float duration;
    public int maxDrones;
    public float timeInterval;

    //FOR BASIC BASIC
    public TowerStats(float range, float fireRate, int damage, int bulletHp,int bulletCount, boolean canShootAir) {
        this.range = range;
        this.fireRate = fireRate;
        this.damage = damage;
        this.bulletHp = bulletHp;
        this.bulletCount = bulletCount;
        this.canShootAir = canShootAir;
        this.canShootTank = false;
    }
    //STATS FOR BOMBER
    public TowerStats(float range, float fireRate, int bombDamage, float bombRadius,int bulletHp, int bulletCount){
        this.range = range;
        this.fireRate = fireRate;
        this.bombDamage = bombDamage;
        this.bombRadius = bombRadius;
        this.bulletHp = bulletHp;
        this.bulletCount = bulletCount;
        this.canShootAir = false;
        this.canShootTank = true;
    }

    //STATS FOR THUMPER
    public TowerStats(float fireRate, int bombDamage, float range){
        this.fireRate = fireRate;
        this.bombDamage = bombDamage;
        this.range = range;
        this.canShootAir = false;
        this.canShootTank = false;
    }

    //STATS FOR SNIPER
    public TowerStats(float range, float fireRate, int damage, int ricochet) {
        this.range = range;
        this.fireRate = fireRate;
        this.damage = damage;
        this.ricochet = ricochet;
        this.canShootAir = true;
        this.canShootTank = true;
    }

    //STATS FOR LASER
    public TowerStats(float range, float fireRate, int damage) {
        this.range = range;
        this.fireRate = fireRate;
        this.damage = damage;
        this.canShootAir = false;
        this.canShootTank = false;

    }

    //STATS FOR SLOW
    public TowerStats(float range, float fireRate, int bulletHp,int bulletCount,float spreadRadius, float slowMult, int poisonDmg, float duration) {
        this.range = range;
        this.fireRate = fireRate;
        this.bulletHp = bulletHp;
        this.bulletCount = bulletCount;
        this.spreadRadius = spreadRadius;
        this.slowMult = slowMult;
        this.poisonDmg = poisonDmg;
        this.duration = duration;
        this.canShootAir = false;

    }

    //FOR BASIC DEPLOYER
    public TowerStats(float range, float fireRate, int damage, int bulletHp,int bulletCount,int maxDrones) {
        this.range = range;
        this.fireRate = fireRate;
        this.damage = damage;
        this.bulletHp = bulletHp;
        this.bulletCount = bulletCount;
        this.maxDrones = maxDrones;
        this.canShootTank = false;
        this.canShootAir = false;
    }

    //FOR BUFF
    public TowerStats(float range,float rangeUp, int dmgUp, float frMult, boolean canShootAir, boolean canShootTank) {
        this.range = range;
        this.rangeUp = rangeUp;
        this.dmgUp = dmgUp;
        this.frMult = frMult;
        this.canShootAir = canShootAir;
        this.canShootTank = canShootTank;
    }
    //FOR COPY
    public TowerStats copy() {
        return new TowerStats(
            this.range,
            this.rangeUp,
            this.dmgUp,
            this.frMult,
            this.canShootAir,
            this.canShootTank
        );
    }






        // Optionally, you can add getters if you prefer encapsulation:
    public float getRange() {
        return range;
    }

    public float getFireRate() {
        return fireRate;
    }

    public int getDamage() {
        return damage;
    }

    public int getBulletHp() {
        return bulletHp;
    }
    public int getBombDamage(){return bombDamage;
    }
    public float getBombRadius(){return bombRadius;}

}
