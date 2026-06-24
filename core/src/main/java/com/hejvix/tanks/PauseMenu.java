package com.hejvix.tanks;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class PauseMenu {
    private final Stage menuStage;
    private final Table menuTable;
    private boolean isMenuVisible;
    TextButton startOverButton;

    public PauseMenu(MyGdxGame game, int numberOfLife, int numberOfEntities, int hp) {
        menuStage = new Stage(new ScreenViewport());
        menuTable = new Table();
        menuTable.setFillParent(true);

        Skin skin = new Skin(Gdx.files.internal("Json//skin.json"));
        TextButton resumeButton = new TextButton("Resume", skin);
        onChange(resumeButton, this::toggleMenu);

        startOverButton = new TextButton("Start over", skin);
        onChange(startOverButton, () -> game.setScreen(new PlayScreen(game, numberOfLife, numberOfEntities, hp)));

        TextButton backToMenu = new TextButton("Back to menu", skin);
        onChange(backToMenu, () -> game.setScreen(new Menu(game)));

        TextButton exitButton = new TextButton("Exit", skin);
        onChange(exitButton, () -> Gdx.app.exit());
        menuTable.add(resumeButton).width(300).height(100).fillX();
        menuTable.row().padTop(30);
        menuTable.add(startOverButton).width(300).height(100).fillX();
        menuTable.row().padTop(30);
        menuTable.add(backToMenu).width(300).height(100).fillX();
        menuTable.row().padTop(30);
        menuTable.add(exitButton).width(300).height(100).fillX();
        menuTable.row().pad(0, 0, 10, 0);
        menuTable.pack();

        Texture texture = new Texture(Gdx.files.internal("background.png"));
        NinePatch ninePatch = new NinePatch(texture);
        NinePatchDrawable backgroundDrawable = new NinePatchDrawable(ninePatch);
        menuTable.setBackground(backgroundDrawable);
        menuTable.setDebug(false);
        menuStage.addActor(menuTable);
        isMenuVisible = false;
    }

    private void onChange(Actor actor, Runnable runnable) {
        actor.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                runnable.run();
            }
        });
    }

    public void render(float delta) {
        if (isMenuVisible) {
            menuStage.act(delta);
            menuStage.draw();
        }
    }

    public void toggleMenu() {
        isMenuVisible = !isMenuVisible;
        if (isMenuVisible) {
            menuStage.addActor(menuTable);
            Gdx.input.setInputProcessor(menuStage);
        } else {
            Gdx.input.setInputProcessor(null);
            menuTable.remove();
        }
    }

    public Stage getStage() {
        return menuStage;
    }

    public boolean isMenuVisible() {
        return isMenuVisible;
    }

    public void dispose() {
        menuStage.dispose();
    }
}
