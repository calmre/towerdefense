package game.TD.dialogs;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Scaling;
import game.TD.Main;
import game.TD.UIManager;

public class EnemyInfo3 extends Dialog {

    public EnemyInfo3(UIManager uiManager) {
        super("Enemy Almanac", uiManager.getSkin());

        // Optional: make full screen size, or smaller as needed
        this.getContentTable().pad(20);

        Texture texture = new Texture(Gdx.files.internal("screens/4.jpg"));
        Image image = new Image(texture);
        image.setScaling(Scaling.fit); // forc

        getContentTable().add(image).size(1500,750);


        TextButton backButton = new TextButton("Back to Game", uiManager.getSkin());
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                hide();
                uiManager.resumeGame(); // Unpause everything
            }
        });
        TextButton enemyButton = new TextButton("Enemies", uiManager.getSkin());
        enemyButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                hide();
                EnemyInfoDialog nextDialog = new EnemyInfoDialog(uiManager);
                uiManager.getUiStage().addActor(nextDialog);
                nextDialog.show(uiManager.getUiStage());

            }
        });

        TextButton prevButton = new TextButton("Prev", uiManager.getSkin());
        prevButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                hide();
                EnemyInfo2 nextDialog = new EnemyInfo2(uiManager);
                uiManager.getUiStage().addActor(nextDialog);
                nextDialog.show(uiManager.getUiStage());

            }
        });
        TextButton nextButton = new TextButton("Next", uiManager.getSkin());
        nextButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                hide();
                EnemyInfo4 nextDialog = new EnemyInfo4(uiManager);
                uiManager.getUiStage().addActor(nextDialog);
                nextDialog.show(uiManager.getUiStage());
            }
        });


        button(backButton);
        button(enemyButton);
        button(prevButton);
        button(nextButton);

        setSize(800, 600); // Optional: adjust size
        setMovable(false);
    }
}
