package game.TD;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.utils.Array;

public class MapManager {
    public final TiledMap map; // The single TMX file
    public Array<TiledMapTileLayer> allLayers = new Array<>();
    private MapRenderer mapRenderer;
    public TiledMapTileLayer currentVisibleLayer;

    public MapManager(TiledMap map) {
        this.map = map;
        for (MapLayer layer : map.getLayers()) {
            if (layer instanceof TiledMapTileLayer) {
                allLayers.add((TiledMapTileLayer)layer);
            }
        }
        currentVisibleLayer = allLayers.first();

    }

    public void setVisibleLayer(String layerName) {
        //Gdx.app.log("called","called");
        TiledMapTileLayer newLayer = (TiledMapTileLayer)map.getLayers().get(layerName);
        if (newLayer != null) {
            currentVisibleLayer = newLayer;
        }
    }

    public String getCurrentVisibleLayerName() {
        if (currentVisibleLayer != null) {
            return currentVisibleLayer.getName();
        }
        return null; // or throw an exception if you prefer
    }

    public void setLayerOpacity(String layerName, float opacity) {
        TiledMapTileLayer layer = (TiledMapTileLayer)map.getLayers().get(layerName);
        if (layer != null) {
            layer.setOpacity(opacity);
        }
    }

}

