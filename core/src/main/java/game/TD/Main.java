package game.TD;

import com.badlogic.gdx.*;
import game.TD.screens.MainMenuScreen;

public class Main extends Game{


    @Override
    public void create() {
        setScreen(new MainMenuScreen(this));
    }

}
