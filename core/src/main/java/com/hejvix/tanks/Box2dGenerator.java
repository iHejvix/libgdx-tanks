package com.hejvix.tanks;

import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Array;
import com.hejvix.tanks.collision.CollisionData;
import com.hejvix.tanks.collision.CollisionType;

public class Box2dGenerator {
    private static final Array<Rectangle> list = new Array<>();

    Box2dGenerator(World world, TiledMap map) {
        BodyDef bDef = new BodyDef();
        bDef.type= BodyDef.BodyType.StaticBody;
        PolygonShape shape = new PolygonShape();
        FixtureDef fixtureDef = new FixtureDef();

        for (RectangleMapObject object : map.getLayers().get("block").getObjects().getByType(RectangleMapObject.class)) {
            Rectangle rect = object.getRectangle();
            bDef.type = BodyDef.BodyType.StaticBody;
            bDef.position.set((rect.x + rect.width / 2) / MyGdxGame.PPM,(rect.y + rect.height / 2) / MyGdxGame.PPM);
            Body body = world.createBody(bDef);
            shape.setAsBox(rect.getWidth()/2/MyGdxGame.PPM,rect.height/2/MyGdxGame.PPM);
            fixtureDef.shape=shape;
            body.createFixture(fixtureDef).setUserData(new CollisionData(CollisionType.WALL, this));
            list.add(rect);
        }
        shape.dispose();
    }
    public static boolean checkCollision(float col, float row){
        for (Rectangle v :list) {
            if ((col >= v.x && col <= v.x + v.width && row >= v.y && row <= v.y + v.height)){
                return false;
            }
        }
        return true;
    }
}
