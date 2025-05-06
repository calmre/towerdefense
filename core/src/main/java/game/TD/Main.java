package game.TD;

import com.badlogic.gdx.*;
import game.TD.screens.GameplayScreen;
import game.TD.screens.MainMenuScreen;
import game.TD.screens.TitleScreen;

public class Main extends Game{


    @Override
    public void create() {
        setScreen(new MainMenuScreen(this));
    }

}
