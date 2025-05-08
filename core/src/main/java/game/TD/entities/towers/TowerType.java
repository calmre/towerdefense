package game.TD.entities.towers;


import game.TD.components.TowerComponent;

public enum TowerType {
    BASIC("basic"),
    BOMBER("row-3-column-1"),
    AOE ("thumper"),
    SNIPER("sniper"),
    LASER("row-2-column-1"),
    SLOW("turret_02_mk1"),
    DEPLOYER("deployer"),
    BUFF("buff");

    //  SNIPER,
 //   CANNON;

    private final String textureName;

    TowerType(String textureName){
        this.textureName = textureName;
    }

    public String getTextureName() {
        return textureName;
    }
    }





/*public enum TowerType {
    BASIC(300, 1.0f, 1, 2, "row-1-column-1"),
    BOMBER(200, 1.5f, 1, 1, "row-3-column-1"),
    SNIPER(500, 3.0f, 1, 0, "sniper_tower"),
    CANNON(300, 2.0f, 1, 0, "cannon_tower");

    private final float range;
    private final float fireRate;
    private final int damage;
    private final int bulletHp;
    private final String textureName;

    // Constructor for the enum to store attributes
    TowerType(float range, float fireRate, int damage, int bulletHp, String textureName) {
        this.range = range;
        this.fireRate = fireRate;
        this.damage = damage;
        this.bulletHp = bulletHp;
        this.textureName = textureName;
    }

    // Getters for each attribute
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

    public String getTextureName() {
        return textureName;
    }

    // Adjust bullet behavior based on the tower level
    public BulletAttributes getBulletAttributes(int level) {
        int bulletDamage = this.getDamage() * level;
        int bulletHp = this.getBulletHp() + level ; // Increase bullet HP based on level
        float spreadAngle = (level > 1) ? 15f : 0f;
        return new BulletAttributes(bulletDamage, bulletHp, spreadAngle);
    }

    // Inner class to hold bullet-specific attributes
    public static class BulletAttributes {
        private final int damage;
        private final int hp;
        private final float spreadAngle;

        public BulletAttributes(int damage, int hp, float spreadAngle) {
            this.damage = damage;
            this.hp = hp;
            this.spreadAngle = spreadAngle;
        }

        public int getDamage() {
            return damage;
        }

        public int getHp() {
            return hp;
        }


        public float getSpreadAngle() {
            return spreadAngle;
        }
    }
}*/
