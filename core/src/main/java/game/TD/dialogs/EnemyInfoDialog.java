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

public class EnemyInfoDialog extends Dialog {

    public EnemyInfoDialog(UIManager uiManager) {
        super("Enemy Almanac", uiManager.getSkin());

        // Optional: make full screen size, or smaller as needed
        this.getContentTable().pad(20);

        Texture texture = new Texture(Gdx.files.internal("screens/1.jpg"));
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

        TextButton towerButton = new TextButton("Towers", uiManager.getSkin());
        towerButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                hide();

                // Create and show the next dialog
                EnemyInfo1 nextDialog = new EnemyInfo1(uiManager);
                uiManager.getUiStage().addActor(nextDialog);
                nextDialog.show(uiManager.getUiStage());
            }
        });

        button(backButton);
        button(towerButton);

        setSize(800, 600); // Optional: adjust size
        setMovable(false);
    }
}
