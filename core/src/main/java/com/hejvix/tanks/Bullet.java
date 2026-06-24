package com.hejvix.tanks;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.hejvix.tanks.collision.CollisionData;
import com.hejvix.tanks.collision.CollisionType;


public class Bullet extends Sprite {
    public Body bulletBody;
    private final World world;
    public boolean isAlive;
    private float lifeTime = 0;


    Bullet(World world, Vector2 tankPosition, Vector2 movePosition, Tank prefix, AssetManager assetManager){
        this.world = world;
        bulletBody = setBulletBody(tankPosition,movePosition, prefix);
        bulletBody.setFixedRotation(true);
        isAlive = true;

        Texture texture = assetManager.get("bullet.png", Texture.class);
        TextureRegion region = new TextureRegion(texture);
        setSize(15f / MyGdxGame.PPM, 25f / MyGdxGame.PPM);
        setOrigin(getWidth()/2,getHeight()/2);
        bulletBody.setLinearVelocity(movePosition.x*5,movePosition.y*5);
        setRegion(region);
    }

    public void rotationUpdate(float rotation){
        setRotation(rotation);
    }

    public void update(float delta){
        if (!isAlive) return;

        lifeTime += delta;
        if (lifeTime >= 5f) {
            isAlive = false;
        }

        setPosition(bulletBody.getPosition().x - getWidth() / 2,
                bulletBody.getPosition().y - getHeight() / 2);
        setRotation(-90f+(float) Math.toDegrees(bulletBody.getLinearVelocity().angleRad()));
    }


    private Body setBulletBody(Vector2 position, Vector2 movePosition, Tank prefix){
        Body body;
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(position.x+movePosition.x/2f,position.y+movePosition.y/2f);
        body = world.createBody(bodyDef);
        CircleShape shape = new CircleShape();
        shape.setRadius(10f/MyGdxGame.PPM);
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.restitution = 1f;
        fixtureDef.density = 0.01f;
        fixtureDef.friction = 0f;
        body.createFixture(fixtureDef)
                .setUserData(new CollisionData(prefix instanceof Entity
                        ? CollisionType.ENEMY_BULLET
                        : CollisionType.PLAYER_BULLET, this));
        shape.dispose();
        return body;
    }

    public void dispose() {
        world.destroyBody(bulletBody);
    }

}

