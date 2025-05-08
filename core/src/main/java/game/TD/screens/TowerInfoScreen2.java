package game.TD.screens;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.*;
import com.badlogic.gdx.utils.viewport.*;
import game.TD.Main;

public class TowerInfoScreen2 implements Screen {
    private final Main game;
    private Stage stage;
    private Skin skin;
    private Texture backgroundTexture;
    private Image backgroundImage;
    private FreeTypeFontGenerator generator;
    
    public TowerInfoScreen2(Main game )
    {
        this.game = game;
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        // Placeholder background image
        backgroundTexture = new Texture(Gdx.files.internal("screens/3.jpg")); // Replace with your background file
        backgroundImage = new Image(backgroundTexture);
        backgroundImage.setFillParent(true);
        stage.addActor(backgroundImage);

        // Load default skin
        skin = new Skin(Gdx.files.internal("uiskin.json"));

        generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/ThaleahFat.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 200;  // Font size
        /// BORDER
        parameter.borderWidth = 10f; // adjust thickness as needed
        parameter.borderColor = Color.BLACK;

        BitmapFont titleFont = generator.generateFont(parameter);

        // Use a standard LibGDX font suited for the game
        Label.LabelStyle titleStyle = new Label.LabelStyle(titleFont, Color.valueOf("#35530A")); // Army khaki title text
        Label title = new Label("Praybeyt\nBenjamin", titleStyle);
        
        
        TextButton menuButton = new TextButton("Back to Main Menu", skin);
        menuButton.getLabel().setFontScale(2f); // Olive drab
        menuButton.getLabel().setColor(Color.valueOf("#6B8E23")); // Olive drab

        TextButton enemyButton = new TextButton("Enemies", skin);
        enemyButton.getLabel().setColor(Color.valueOf("#6B8E23")); // Olive drab
        enemyButton.getLabel().setFontScale(2f); // Olive drab
        
        TextButton nextButton = new TextButton("Next", skin);
        nextButton.getLabel().setColor(Color.valueOf("#6B8E23")); // Olive drab
        nextButton.getLabel().setFontScale(2f); // Olive drab

        
        TextButton backButton = new TextButton("Back", skin);
        backButton.getLabel().setColor(Color.valueOf("#6B8E23")); // Olive drab
        backButton.getLabel().setFontScale(2f); // Olive drab


        // Button listeners
        menuButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MainMenuScreen(game)); // Replace with your actual game screen
            }
        });


        enemyButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
            	game.setScreen(new EnemyInfoScreen(game));
            }
        });
        
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
            	game.setScreen(new TowerInfoScreen1(game));
            }
        });

        
        
        nextButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
            	game.setScreen(new TowerInfoScreen3(game));
            }
        });


        // Layout UI
        Table table = new Table();
        table.setFillParent(true);
        table.bottom().pad(10);

        table.add(menuButton).width(400).height(100).padRight(10);
        table.add(enemyButton).width(400).height(100).padRight(10);
        table.add(backButton).width(400).height(100).padRight(10);
        table.add(nextButton).width(400).height(100).padRight(10);

        stage.addActor(table);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {
        stage.dispose();
        skin.dispose();
        backgroundTexture.dispose();
        generator.dispose();

    }
}
