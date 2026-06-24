package com.hejvix.tanks;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class Menu implements Screen {
    private final Stage stage;
    private int numberEntity = 1;
    private int hpEntity = 1;
    private int hpPlayer = 100;

    Menu(MyGdxGame game){
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Texture texture = new Texture(Gdx.files.internal("background.png"));
        NinePatch ninePatch = new NinePatch(texture);
        NinePatchDrawable backgroundDrawable = new NinePatchDrawable(ninePatch);

        Skin skin = new Skin(Gdx.files.internal("Json//skin.json"));
        Skin fontSkin = new Skin(Gdx.files.internal("Json//font//font.json"));
        Skin skin2 = new Skin(Gdx.files.internal("Json//font2//uiskin.json"));


        //options table
        Table optionsTable = new Table();
        optionsTable.setFillParent(true);

        TextButton closeButton = new TextButton("Close",skin);
        Label sizeSliderLabel = new Label("Size: ", skin2);
        sizeSliderLabel.setColor(Color.BLACK);
        Slider sizeSlider = new Slider(400,Gdx.graphics.getHeight(),50,false,skin2);
        sizeSlider.setValue(Gdx.graphics.getWidth());
        Label entitySliderLabel = new Label("Numbers of entity: ", skin2);
        entitySliderLabel.setColor(Color.BLACK);
        Slider entitySlider = new Slider(1,5,1,false,skin2);
        Label lifeSliderLabel = new Label("Numbers of enemies HP: ", skin2);
        lifeSliderLabel.setColor(Color.BLACK);
        entitySliderLabel.setColor(Color.BLACK);
        Slider lifeSlider = new Slider(1,10,1,false,skin2);
        Label lifeSliderPlayerlabel = new Label("Your hp: ", skin2);
        lifeSliderPlayerlabel.setColor(Color.BLACK);
        Slider lifeSliderPlayer = new Slider(1,5,1,false,skin2);
        TextButton applyButton = new TextButton("Apply",skin);
        //Options table add
        optionsTable.add(closeButton).top().padLeft(5).padTop(15).width(250).height(100);
        optionsTable.row();
        optionsTable.add(sizeSliderLabel);
        optionsTable.row();
        optionsTable.add(sizeSlider).width(250).height(100);
        optionsTable.row();
        optionsTable.add(entitySliderLabel);
        optionsTable.row();
        optionsTable.add(entitySlider).width(250).height(100);
        optionsTable.row();
        optionsTable.add(lifeSliderLabel);
        optionsTable.row();
        optionsTable.add(lifeSlider).width(250).height(100);
        optionsTable.row();
        optionsTable.add(lifeSliderPlayerlabel);
        optionsTable.row();
        optionsTable.add(lifeSliderPlayer);
        optionsTable.row();
        optionsTable.add(applyButton).width(250).height(100);
        optionsTable.setBackground(backgroundDrawable);

        //Options table change listener
        changeListener(applyButton, () -> {
            Gdx.graphics.setWindowedMode((int) sizeSlider.getValue(), (int) (sizeSlider.getValue() * 9f / 16f));
            optionsTable.remove();
            stage.addActor(table);
        });

        changeListener(closeButton, ()->{
            sizeSlider.setValue(Gdx.graphics.getWidth());
            optionsTable.remove();
            stage.addActor(table);
        });

        changeListener(sizeSlider, () -> sizeSliderLabel.setText("Size: "+String.format(String.valueOf(sizeSlider.getValue()))));

        changeListener(entitySlider, () -> {
            numberEntity = (int) entitySlider.getValue();
            entitySliderLabel.setText("Numbers of entity: " + numberEntity);
        });

        changeListener(lifeSlider, () ->{
            hpEntity = (int) lifeSlider.getValue();
            lifeSliderLabel.setText("Numbers of enemies HP: " + hpEntity);
        });

        changeListener(lifeSliderPlayer, () -> {
            hpPlayer = (int) lifeSliderPlayer.getValue();
            lifeSliderPlayerlabel.setText("Your hp: " + hpPlayer);
        });

        //Main table
        Label titleLabel = new Label("TANKS", fontSkin);
        titleLabel.setColor(Color.WHITE); // Lepiej wygląda na ciemnym tle, zależnie od tła
        table.add(titleLabel).padBottom(50).row();

        TextButton singlePlayerButton = new TextButton("Singleplayer", skin);
        table.add(singlePlayerButton).pad(10).width(350).height(80).row();

        changeListener(singlePlayerButton, ()-> {
            game.setScreen(new PlayScreen(game, hpEntity, numberEntity, hpPlayer));
            table.remove();
            optionsTable.remove();
        });

        TextButton multiPlayerButton = new TextButton("Multiplayer (Wkrotce)", skin);
        table.add(multiPlayerButton).pad(10).width(350).height(80).row();
        // Na razie bez akcji

        TextButton optionButton = new TextButton("Settings", skin);
        table.add(optionButton).pad(10).width(350).height(80).row();
        changeListener(optionButton, ()->{
            table.remove();
            stage.addActor(optionsTable);
        });

        TextButton exitButton = new TextButton("Exit", skin);
        changeListener(exitButton, () -> Gdx.app.exit());
        table.add(exitButton).padTop(30).width(350).height(80).row();
        
        table.setBackground(backgroundDrawable);
    }

    private static void changeListener(Actor actor, Runnable runnable) {
        actor.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                runnable.run();
            }
        });
    }
    @Override
    public void show() {

    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(new Color(204, 255, 122,1)); //FIXME
        stage.getViewport().apply();
        stage.act();
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        stage.getViewport().update(width,height,true);
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}

