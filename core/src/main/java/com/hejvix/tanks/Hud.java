package com.hejvix.tanks;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FillViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class Hud implements Disposable {
    public Stage stage;
    private final Table table2;
    private final Label tank1;
    private final Array<Label> entityList;
    private final Label hpLabel;
    private final Label fps;
    private final ShapeRenderer shapeRenderer;

    Hud(SpriteBatch batch, ArrayList<Entity> entities) {
        Viewport viewport = new ExtendViewport(1280, 720, new OrthographicCamera());
        stage = new Stage(viewport,batch);
        Table table1 = new Table();
        table1.top().left();
        table1.setFillParent(true);
        tank1 = new Label("You: ", new Label.LabelStyle(new BitmapFont(), Color.WHITE));  //zycia itp
        hpLabel = new Label("HP: ", new Label.LabelStyle(new BitmapFont(), Color.WHITE));
        fps = new Label("FPS: ", new Label.LabelStyle(new BitmapFont(), Color.WHITE));

        table1.add(tank1).pad(20,20,10,20);
        table1.add(hpLabel).padTop(10).row();
        table1.add(fps).padLeft(20);

        entityList = new Array<>();

        table2 = new Table();
        table2.top().right().padTop(250);
        table2.setFillParent(true);
        AtomicInteger i = new AtomicInteger();
        entities.forEach(e -> {
            Label label = new Label("Enemy: " + (i.getAndIncrement() + 1) + "   Hp: " + e.getHp(),
                    new Label.LabelStyle(new BitmapFont(), Color.WHITE));

            table2.add(label).padRight(25).padBottom(10);
            table2.row();

            entityList.add(label);
        });

        stage.addActor(table1);
        stage.addActor(table2);

        shapeRenderer = new ShapeRenderer();
    }

    @Override
    public void dispose() {
        stage.dispose();
        shapeRenderer.dispose();
    }

    public void update(float x1, float y1, ArrayList<Entity> entities, int hp) {
        tank1.setText("You: X: " + Math.round(x1) + " Y: " + Math.round(y1));
        hpLabel.setText("HP: " + hp);

        fps.setText("FPS: " + Gdx.graphics.getFramesPerSecond());

        AtomicInteger i = new AtomicInteger();
        entityList.forEach(e -> {
            int value = i.getAndIncrement();
            e.setText("Enemy: " + (value + 1) + "   HP: " + entities.get(value).getHp());
        });
    }

    public void renderMinimap(float playerX, float playerY, ArrayList<Entity> entities) {
        Gdx.gl.glEnable(com.badlogic.gdx.graphics.GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(com.badlogic.gdx.graphics.GL20.GL_SRC_ALPHA, com.badlogic.gdx.graphics.GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(stage.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        float minimapSize = 200f;
        float padding = 20f;
        float startX = stage.getViewport().getWorldWidth() - minimapSize - padding;
        float startY = stage.getViewport().getWorldHeight() - minimapSize - padding;

        shapeRenderer.setColor(new Color(0, 0, 0, 0.5f));
        shapeRenderer.rect(startX, startY, minimapSize, minimapSize);

        float scale = minimapSize / MyGdxGame.MAP_SIZE;

        shapeRenderer.setColor(Color.DARK_GRAY);
        if (MapGenerator.grid != null) {
            for(int x = 0; x < MapGenerator.MAP_WIDTH; x++) {
                for(int y = 0; y < MapGenerator.MAP_HEIGHT; y++) {
                     if (MapGenerator.grid[x][y]) {
                         shapeRenderer.rect(startX + x * MyGdxGame.TILE_SIZE * scale, startY + y * MyGdxGame.TILE_SIZE * scale, Math.max(1f, MyGdxGame.TILE_SIZE * scale), Math.max(1f, MyGdxGame.TILE_SIZE * scale));
                     }
                }
            }
        }

        shapeRenderer.setColor(Color.RED);
        for(Entity e : entities) {
            if(e.getIsAlive()) {
                 shapeRenderer.circle(startX + e.tbody.getPosition().x * MyGdxGame.PPM * scale, startY + e.tbody.getPosition().y * MyGdxGame.PPM * scale, 4f);
            }
        }

        shapeRenderer.setColor(Color.GREEN);
        shapeRenderer.circle(startX + playerX * scale, startY + playerY * scale, 4f);

        shapeRenderer.end();
        Gdx.gl.glDisable(com.badlogic.gdx.graphics.GL20.GL_BLEND);
    }
}

