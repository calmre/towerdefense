package game.TD.waves;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import java.util.ArrayList;
import java.util.List;

public class WaveLoader {
    public static List<WaveData> loadWaves(String filePath) {
        FileHandle file = Gdx.files.internal(filePath);
        String jsonString = file.readString();

        JsonValue root = new JsonReader().parse(jsonString);
        List<WaveData> waves = new ArrayList<>();
        Json json = new Json();

        for (JsonValue waveJson : root) {
            WaveData wave = json.fromJson(WaveData.class, waveJson.toString());
            waves.add(wave);
        }

        return waves;
    }
}
