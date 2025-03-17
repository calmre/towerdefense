package game.TD;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FillViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.Gdx;



/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private Texture map, towerSheet;
    TextureRegion towerSprite;
    private OrthographicCamera camera;
    private Viewport viewport;
    private ShapeRenderer shapeRenderer;
    private Stage stage;
    private Label debugText;



    private static final int WORLD_WIDTH = 1600;
    private static final int WORLD_HEIGHT = 900;


    @Override
    public void create() {
        batch = new SpriteBatch();
        map = new Texture("map/straight.png");
        towerSheet = new Texture("towers/basic_tower.png");


        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH,WORLD_HEIGHT,camera);
        viewport.apply();

        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);


        camera.position.set(WORLD_HEIGHT/2f,WORLD_HEIGHT/2f,0);
        camera.zoom -= 0.3f;
        camera.update();
        int offsetX = 25;  // Adjust these to match the correct part of your sprite sheet
        int offsetY = 17;
        int frameWidth = 80;  // Change this to your sprite width
        int frameHeight = 80; // Change this to your sprite height

        // This creates a 2D array of TextureRegions
        towerSprite = new TextureRegion(towerSheet,offsetX,offsetY,frameWidth, frameHeight);


        shapeRenderer = new ShapeRenderer();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true); // Recalculate viewport when the window size changes
    }


    @Override
    public void render() {
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        batch.setProjectionMatrix(camera.combined);

        float towerX = WORLD_WIDTH/2f-towerSprite.getRegionWidth()/2f;
        float towerY = WORLD_HEIGHT/2f+20;

        batch.begin();
        batch.draw(map,0,0,WORLD_WIDTH,WORLD_HEIGHT);
        batch.draw(towerSprite, towerX,towerY);
        batch.end();

        drawBorder(towerSprite,towerX,towerY);
    }

    @Override
    public void dispose() {
        batch.dispose();
        map.dispose();
    }


    private void drawBorder(TextureRegion region, float x, float y) {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.RED);

        // Get the width and height from the TextureRegion
        float width = region.getRegionWidth();
        float height = region.getRegionHeight();

        // Adjust so it matches the sprite's position exactly
        float scaleFactor = camera.zoom;
        shapeRenderer.rect(x, y, width, height);

        shapeRenderer.end();
    }
}
