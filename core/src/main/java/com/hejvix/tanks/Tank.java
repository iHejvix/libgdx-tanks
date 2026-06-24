package com.hejvix.tanks;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Array;
import com.hejvix.tanks.collision.CollisionData;
import com.hejvix.tanks.collision.CollisionType;

import java.util.Random;

public class Tank extends Sprite {
    protected World world;
    public Body tbody;
    protected Texture texture;
    protected final Array<Bullet> deleteBody;
    protected final Array<Bullet> activeBulletBody;
    private final float intervalShot = 1.5f;
    private float lastShotTime = intervalShot;
    protected Fixture tankFixture;
    private boolean isAlive = true;
    private final Vector2 size = new Vector2(20 / MyGdxGame.PPM,22 / MyGdxGame.PPM);
    private int hp;
    protected AssetManager assetManager;

    Tank(World world, int hp, AssetManager assetManager, float spawnX, float spawnY){
        this.hp = hp;
        this.world = world;
        this.assetManager = assetManager;
        deleteBody = new Array<>();
        activeBulletBody = new Array<>();
        texture = assetManager.get("blue.png", Texture.class);
        TextureRegion region = new TextureRegion(texture);
        setSize(size.x * 2, size.y * 2);
        setRegion(region);
        setOrigin(getWidth()/2,getHeight()/2);
        tbody = createbody(true, spawnX, spawnY);

        tbody.setFixedRotation(true);
    }

    public Body createbody(boolean type, float x, float y){
        Body body;
        BodyDef bodyDef = new BodyDef();
        if(type)
            bodyDef.type = BodyDef.BodyType.DynamicBody;
        else
            bodyDef.type = BodyDef.BodyType.StaticBody;
        bodyDef.position.set(x/MyGdxGame.PPM, y/MyGdxGame.PPM);
        body = world.createBody(bodyDef);
        PolygonShape shape = new PolygonShape();
        shape.setAsBox(size.x, size.y); 
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.restitution = 0f;
        fixtureDef.friction = 1f;
        fixtureDef.density = 300f;
        tankFixture = body.createFixture(fixtureDef);
        tankFixture.setUserData(new CollisionData(CollisionType.PLAYER, this));

        shape.dispose();
        return body;
    }

    public void update(float delta) {
        if (isAlive) {
            lastShotTime += Gdx.graphics.getDeltaTime();
            setPosition(tbody.getPosition().x - getWidth()/2, tbody.getPosition().y - getHeight()/2);
            setRotation((float) Math.toDegrees(tbody.getAngle()));

            if (!world.isLocked()) {
                for (Bullet bullet : deleteBody){
                    bullet.dispose();
                    activeBulletBody.removeValue(bullet, true);
                }
            }

            if (!deleteBody.isEmpty()) {
                deleteBody.clear();
            }
        }
    }

    public void render(SpriteBatch batch) {
        draw(batch);

        for (Bullet b : activeBulletBody) {
            if (!b.isAlive) {
                deleteBody.add(b);
            }

            b.draw(batch);
            b.update(Gdx.graphics.getDeltaTime());
        }
    }

    public void shotBall() {
        if(lastShotTime >= intervalShot && isAlive) {
           Bullet bullet = new Bullet(world, tbody.getPosition(), new Vector2((float)
                    Math.sin(Math.toRadians(-getRotation())), (float) Math.cos(Math.toRadians(getRotation())))
                   ,this, assetManager);
            activeBulletBody.add(bullet);
            bullet.rotationUpdate(getRotation());
            lastShotTime = 0;
        }
    }

    public boolean isBulletBody(Body body) {
        for (Bullet b : activeBulletBody) {
            if (b.bulletBody == body && b.isAlive) {
                return true;
            }
        }
        return false;
    }
    
    public void destroyBulletBody(Body body) {
        for (Bullet b : activeBulletBody) {
            if (b.bulletBody == body && b.isAlive) {
                b.isAlive = false;
                deleteBody.add(b);
            }
        }
    }

    public void dispose() {
        world.destroyBody(tbody);
        for(Bullet b: activeBulletBody){
            b.dispose();
        }
        for (Bullet b: deleteBody){
            if (activeBulletBody.contains(b, true)) {
                continue;
            }
            b.dispose();
        }
    }

    public Vector2 getSize() {
        return size;
    }

    public float getRadius() {
        return (float) Math.sqrt(size.x * size.x + size.y + size.y);
    }

    public boolean getIsAlive() {
        return isAlive;
    }

    public void setIsAlive(boolean isAlive) {
        this.isAlive = isAlive;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public void decreaseHp() {
        this.hp--;
    }
}

