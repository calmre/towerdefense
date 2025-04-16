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

    public float spreadRadius;
    public float slowMult;
    public int poisonDmg;
    public float duration;


    public TowerStats(float range, float fireRate, int damage, int bulletHp,int bulletCount) {
        this.range = range;
        this.fireRate = fireRate;
        this.damage = damage;
        this.bulletHp = bulletHp;
        this.bulletCount = bulletCount;
    }
    //STATS FOR BOMBER
    public TowerStats(float range, float fireRate, int bombDamage, float bombRadius,int bulletHp, int bulletCount){
        this.range = range;
        this.fireRate = fireRate;
        this.bombDamage = bombDamage;
        this.bombRadius = bombRadius;
        this.bulletHp = bulletHp;
        this.bulletCount = bulletCount;
    }

    //STATS FOR THUMPER
    public TowerStats(float fireRate, int bombDamage, float bombRadius){
        this.fireRate = fireRate;
        this.bombDamage = bombDamage;
        this.bombRadius = bombRadius;
    }

    //STATS FOR SNIPER
    public TowerStats(float range, float fireRate, int damage, int ricochet) {
        this.range = range;
        this.fireRate = fireRate;
        this.damage = damage;
        this.ricochet = ricochet;
    }

    //STATS FOR LASER
    public TowerStats(float range, float fireRate, int damage) {
        this.range = range;
        this.fireRate = fireRate;
        this.damage = damage;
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
