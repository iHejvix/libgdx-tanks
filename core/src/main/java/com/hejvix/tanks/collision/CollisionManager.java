package com.hejvix.tanks.collision;

import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Array;
import com.hejvix.tanks.Bullet;
import com.hejvix.tanks.EndMenu;
import com.hejvix.tanks.Entity;
import com.hejvix.tanks.Tank;

import java.util.ArrayList;

public class CollisionManager implements ContactListener {
    World world;
    ArrayList<Entity> entities;
    EndMenu endMenu;
    Array<Entity> toDestroy;

    public CollisionManager(World world, ArrayList<Entity> entities, EndMenu endMenu, Array<Entity> toDestroy) {
        this.world = world;
        this.entities = entities;
        this.endMenu = endMenu;
        this.toDestroy = toDestroy;

    }

    @Override
    public void beginContact(Contact contact) {
        Fixture fixtureA = contact.getFixtureA();
        Fixture fixtureB = contact.getFixtureB();

        CollisionData dataA = (CollisionData) fixtureA.getUserData();
        CollisionData dataB = (CollisionData) fixtureB.getUserData();

        if (dataA == null || dataB == null) {
            return;
        }

        CollisionType typeA = dataA.type();
        CollisionType typeB = dataB.type();

        processCollision(dataA, dataB, typeA, typeB);
        processCollision(dataB, dataA, typeB, typeA);
    }

    private void processCollision(CollisionData data1, CollisionData data2, CollisionType type1, CollisionType type2) {
        if (type1 == CollisionType.ENTITY && (type2 == CollisionType.PLAYER_BULLET || type2 == CollisionType.ENEMY_BULLET)) {
            handleEntityHit((Entity) data1.reference(), (Bullet) data2.reference(), type2);
        } else if (type1 == CollisionType.PLAYER && (type2 == CollisionType.PLAYER_BULLET || type2 == CollisionType.ENEMY_BULLET)) {
            handlePlayerHit((Tank) data1.reference(), (Bullet) data2.reference());
        }
    }

    private void handleEntityHit(Entity entity, Bullet bullet, CollisionType type) {
        switch (type) {
            case PLAYER_BULLET -> {
                entity.decreaseHp();

                if (entity.getHp() <= 0) {
                    if (!toDestroy.contains(entity, true)) {
                        toDestroy.add(entity);
                    }
                }

                if (allEntitiesDestroyed()) {
                    endMenu.setLabel("You win");
                    endMenu.setVisible(true);
                }

                bullet.isAlive = false;
            }
            case ENEMY_BULLET -> bullet.isAlive = false;
        }
    }

    private void handlePlayerHit(Tank player, Bullet bullet) {
        player.decreaseHp();
        if (player.getHp() <= 0) {
            endMenu.setLabel("You lost");
            endMenu.setVisible(true);
        }
        bullet.isAlive = false;
    }

    private boolean allEntitiesDestroyed() {
        return entities.stream().allMatch(entity -> entity.getHp() <= 0);
    }

    @Override
    public void endContact(Contact contact) {

    }

    @Override
    public void preSolve(Contact contact, Manifold oldManifold) {

    }

    @Override
    public void postSolve(Contact contact, ContactImpulse impulse) {

    }
}
