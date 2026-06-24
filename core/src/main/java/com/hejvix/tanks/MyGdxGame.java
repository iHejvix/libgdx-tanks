package com.hejvix.tanks;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class MyGdxGame extends Game {
	public SpriteBatch batch;
	public AssetManager assetManager;
	public final static float PPM = 100f;
	public final static float TILE_SIZE = 64f;
	public final static float MAP_SIZE = MapGenerator.MAP_WIDTH * TILE_SIZE;
	public final static float TEST = 70f;
	public final static float DISTANCE = 100f;
	public final static float SPREAD_NODE = TILE_SIZE /2f;

	@Override
	public void create() {
		batch = new SpriteBatch();
		assetManager = new AssetManager();
		
		assetManager.load("blue.png", Texture.class);
		assetManager.load("tank.png", Texture.class);
		assetManager.load("bullet.png", Texture.class);
		assetManager.finishLoading();

		setScreen(new Menu(this));
	}

	public void render(){
		super.render();
	}

	@Override
	public void resize(int width, int height) {
		super.resize(width, height);
	}

	@Override
	public void dispose() {
		batch.dispose();
		assetManager.dispose();
	}
}
