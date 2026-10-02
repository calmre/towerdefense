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

public class MainMenuScreen implements Screen {
    private final Main game;
    private Stage stage;
    private Skin skin;
    private Texture backgroundTexture;
    private Image backgroundImage;
    private FreeTypeFontGenerator generator;
    public MainMenuScreen(Main game )
    {
        this.game = game;
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        // Placeholder background image
        backgroundTexture = new Texture(Gdx.files.internal("brick.png")); // Replace with your background file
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

        TextButton playButton = new TextButton("Play", skin);
        playButton.getLabel().setFontScale(2f); // Olive drab
        playButton.getLabel().setColor(Color.valueOf("#6B8E23")); // Olive drab


        TextButton almanacButton = new TextButton("Battle Almanac", skin);
        almanacButton.getLabel().setColor(Color.valueOf("#6B8E23")); // Olive drab
        almanacButton.getLabel().setFontScale(2f); // Olive drab

        TextButton exitButton = new TextButton("Exit", skin);
        exitButton.getLabel().setColor(Color.valueOf("#6B8E23")); // Olive drab
        exitButton.getLabel().setFontScale(2f); // Olive drab

        TextButton testGameButton = new TextButton("TestGame", skin);
        testGameButton.getLabel().setColor(Color.valueOf("#6B8E23")); // Olive drab
        testGameButton.getLabel().setFontScale(2f); // Olive drab

        // Button listeners
        playButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new GameplayScreen(game)); // Replace with your actual game screen
            }
        });


        almanacButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
            	game.setScreen(new EnemyInfoScreen(game));
            }
        });


        exitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit();
            }
        });

        testGameButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new NewGameScreen(game)); 
            }
        });



        // Layout UI
        Table table = new Table();
        table.setFillParent(true);
        table.center();

        table.add(title).padBottom(40).row();
        table.add(playButton).width(400).height(100).pad(10).row();
        table.add(almanacButton).width(400).height(100).pad(10).row();
        table.add(exitButton).width(400).height(100).pad(10).row();
        table.add(testGameButton).width(400).height(100).pad(10).row();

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
