package game.TD.entities.towers;

public class TowerStats {
    public float range;
    public float fireRate;
    public int damage;
    public int bulletHp;
    public int bulletCount;
    public int bombDamage;
    public float bombRadius;
    public int ricochet;
    public boolean canShootAir;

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

    }

    //STATS FOR THUMPER
    public TowerStats(float fireRate, int bombDamage, float range){
        this.fireRate = fireRate;
        this.bombDamage = bombDamage;
        this.range = range;
        this.canShootAir = false;

    }

    //STATS FOR SNIPER
    public TowerStats(float range, float fireRate, int damage, int ricochet) {
        this.range = range;
        this.fireRate = fireRate;
        this.damage = damage;
        this.ricochet = ricochet;
        this.canShootAir = true;

    }

    //STATS FOR LASER
    public TowerStats(float range, float fireRate, int damage) {
        this.range = range;
        this.fireRate = fireRate;
        this.damage = damage;
        this.canShootAir = false;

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
    }

    //FOR BUFF
    public TowerStats(float rangeUp, float dmgUp, int penUp, boolean canShootAir, int canShootTank) {
        this.range = range;
        this.fireRate = fireRate;
        this.damage = damage;
        this.bulletHp = bulletHp;
        this.bulletCount = bulletCount;
        this.maxDrones = maxDrones;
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
