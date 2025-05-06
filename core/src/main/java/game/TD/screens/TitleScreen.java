package game.TD.screens;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import game.TD.Main;

public class TitleScreen implements Screen {

    private final Main game;
    private Stage stage;
    private BitmapFont font;
    private Skin skin;

    public TitleScreen(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        font = new BitmapFont(); // Simple default font
        skin = new Skin(Gdx.files.internal("uiskin.json")); // LibGDX default skin (make sure you have it!)

        // Title label
        Label titleLabel = new Label("Tower Defense Game", skin, "default");
        titleLabel.setFontScale(2f); // Make it bigger
        titleLabel.setPosition(
            Gdx.graphics.getWidth() / 2f - titleLabel.getWidth() / 2f,
            Gdx.graphics.getHeight() - 100
        );
        stage.addActor(titleLabel);

        // Start Button
        TextButton startButton = new TextButton("Start", skin);
        startButton.setSize(200, 60);
        startButton.setPosition(
            Gdx.graphics.getWidth() / 2f - startButton.getWidth() / 2f,
            Gdx.graphics.getHeight() / 2f
        );
        startButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameplayScreen(game));
            }
        });

        // Exit Button
        TextButton exitButton = new TextButton("Exit", skin);
        exitButton.setSize(200, 60);
        exitButton.setPosition(
            Gdx.graphics.getWidth() / 2f - exitButton.getWidth() / 2f,
            Gdx.graphics.getHeight() / 2f - 80
        );
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        stage.addActor(startButton);
        stage.addActor(exitButton);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override
    public void dispose() {
        stage.dispose();
        font.dispose();
        skin.dispose();
    }
}
