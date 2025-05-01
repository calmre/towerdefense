package game.TD.entities.towers;

public class TowerStats {
    public float range,rangeUp;
    public float fireRate,frMult;
    public int damage,dmgUp;
    public int bulletHp,penUp;
    public int bulletCount;
    public int bombDamage;
    public float bombRadius,interval;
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
    public TowerStats(float range, float fireRate, int bulletHp,int bulletCount,float spreadRadius, float slowMult, int poisonDmg,float interval, float duration) {
        this.range = range;
        this.fireRate = fireRate;
        this.bulletHp = bulletHp;
        this.bulletCount = bulletCount;
        this.spreadRadius = spreadRadius;
        this.slowMult = slowMult;
        this.poisonDmg = poisonDmg;
        this.interval = interval;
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

    public TowerStats(TowerStats other) {
        // Copy all fields from 'other' to 'this'
        this.range = other.range;
        this.rangeUp = other.rangeUp;
        this.fireRate = other.fireRate;
        this.frMult = other.frMult;
        this.damage = other.damage;
        this.dmgUp = other.dmgUp;
        this.bulletHp = other.bulletHp;
        this.penUp = other.penUp;
        this.bulletCount = other.bulletCount;
        this.bombDamage = other.bombDamage;
        this.bombRadius = other.bombRadius;
        this.ricochet = other.ricochet;
        this.canShootAir = other.canShootAir;
        this.canShootTank = other.canShootTank;
        this.spreadRadius = other.spreadRadius;
        this.slowMult = other.slowMult;
        this.poisonDmg = other.poisonDmg;
        this.duration = other.duration;
        this.maxDrones = other.maxDrones;
        this.timeInterval = other.timeInterval;
    }

    public TowerStats copy() {
        // Create new instance using copy constructor (copies ALL fields)
        TowerStats copy = new TowerStats(this);

        // Reset buff-specific fields to defaults (since this is a fresh buff application)
        copy.rangeUp = 0;
        copy.dmgUp = 0;
        copy.frMult = 0;
        // Note: Don't reset canShootAir/canShootTank - those are cumulative

        return copy;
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
