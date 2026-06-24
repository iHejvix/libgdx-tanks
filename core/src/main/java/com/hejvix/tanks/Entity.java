package com.hejvix.tanks;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ai.pfa.GraphPath;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Queue;
import com.hejvix.tanks.collision.CollisionData;
import com.hejvix.tanks.collision.CollisionType;


public class Entity extends Tank {
    private final Graph graph;
    private Node currentNode;
    public final Queue<Node> queue = new Queue<>();
    private float angle;
    private Vector2 tankPosition;
    public boolean isDrive;
    private boolean isAlive = true;


    public Entity(World world, Node startNode, Graph graph, int hp, com.badlogic.gdx.assets.AssetManager assetManager) {
        super(world, hp, assetManager, startNode.tilePos.x, startNode.tilePos.y);
        tankFixture.setUserData(new CollisionData(CollisionType.ENTITY, this));
        tbody.setTransform(new Vector2(startNode.tilePos.x / MyGdxGame.PPM,startNode.tilePos.y / MyGdxGame.PPM), 0);
        this.texture = assetManager.get("tank.png", Texture.class);
        TextureRegion region = new TextureRegion(texture);
        setRegion(region);
        this.graph = graph;
        currentNode = startNode;
        tankPosition = new Vector2();
        isDrive = true;
    }


    public void update(float delta) {
        super.update(delta);

        checkCollision();
        if (tbody.getLinearVelocity().x != 0 || tbody.getLinearVelocity().y != 0 ) {
            setRotation(approach((float) ((Math.toDegrees(angle) - 90)), getRotation(), delta * 500));
            tbody.setTransform(tbody.getPosition(), (float) Math.toRadians(getRotation()));
        }

//        if (tbody.getLinearVelocity() == Vector2.Zero) {
//            isDrive = false;
//        }
//
//        if (tbody.getLinearVelocity() != Vector2.Zero && !isDrive) {
//            isDrive = true;
//        }
    }

    private float approach(float goal, float current, float dt) {
        float diff = ((goal - current + 180) % 360) - 180;
        if (diff < -180) {
            diff += 360;
        }
        if (diff > 180) {
            diff -= 360;
        }

        if (diff > dt) {
            return current + dt;
        }
        if (diff < -dt) {
            return current - dt;
        }
        return goal;
    }

    public static float interpolateAngle(float target, float current, float delta) {
        float distance = ((target - current + 540) % 360) - 180;

        return current + (distance * 10f * delta);
    }

    public void destroyEntity() {
        setAlive(false);
        world.destroyBody(tbody);
    }

    public void setTankPosition(Vector2 position) {
        tankPosition = position;
    }

    public void setGoal (Node goalNode) {
        if (queue.size == 0 && isAlive) {
            GraphPath<Node> graphPath = graph.findPath(currentNode, goalNode);
            graphPath.forEach(queue::addLast);
        }
    }


    private int findCurrentNode(Entity entity) {
        Array<Node> array = new Array<>(graph.nodes);
        for (Node n : array) {
            if (entity.tbody.getPosition().x * MyGdxGame.PPM >= n.tilePos.x
                    && entity.tbody.getPosition().x * MyGdxGame.PPM <= n.tilePos.x + MyGdxGame.TILE_SIZE
                    && entity.tbody.getPosition().y * MyGdxGame.PPM >= n.tilePos.y
                    && entity.tbody.getPosition().y * MyGdxGame.PPM <= n.tilePos.y + MyGdxGame.TILE_SIZE) {
                return n.index;
            }
        }
        return -1;
    }
    private void checkCollision() {
        boolean isShooting = false;
        if (distance() < 250 && bresenham(
                new Vector2(tbody.getPosition().x * MyGdxGame.PPM, tbody.getPosition().y * MyGdxGame.PPM),
                new Vector2(tankPosition.x * MyGdxGame.PPM, tankPosition.y * MyGdxGame.PPM))) {

            isShooting = true;
            tbody.setLinearVelocity(Vector2.Zero);

            float degree = MathUtils.radiansToDegrees * MathUtils.atan2(
                    tankPosition.y - tbody.getPosition().y,
                    tankPosition.x - tbody.getPosition().x) - 90f;

            float approachResult = approach(degree, getRotation(), Gdx.graphics.getDeltaTime() * 100);

            tbody.setTransform(tbody.getPosition(), MathUtils.degreesToRadians * approachResult);
            shotBall();
        }

        if (!isShooting && queue.size > 0) {
            Node targetNode = queue.first();

            float dist = Vector2.dst(tbody.getPosition().x * MyGdxGame.PPM, tbody.getPosition().y * MyGdxGame.PPM,
                    targetNode.tilePos.x, targetNode.tilePos.y);

            if (dist < 10) {
                nextNode();
            } else {
                setVelocity();
            }

            if (dist > MyGdxGame.TILE_SIZE * 1.5f) {
                this.currentNode = getClosestNode();
                queue.clear();
            }
        }
    }

    private Node getClosestNode() {
        Node closest = null;
        float minDist = Float.MAX_VALUE;
        for (Node n : graph.nodes) {
            float dist = Vector2.dst(tbody.getPosition().x * MyGdxGame.PPM, tbody.getPosition().y * MyGdxGame.PPM,
                    n.tilePos.x, n.tilePos.y);
            if (dist < minDist) {
                minDist = dist;
                closest = n;
            }
        }
        return closest;
    }

        private boolean bresenham(Vector2 v1, Vector2 v2) {
        Array<Vector2> array = new Array<>();
        float dx = Math.abs(v2.x - v1.x);
        float dy = Math.abs(v2.y - v1.y);
        float sx, sy;
        if (v1.x < v2.x) {
            sx = 1;
        } else {
            sx = -1;
        }
        if (v1.y < v2.y) {
            sy = 1;
        } else {
            sy = -1;
        }
        float err = dx - dy;
        float e2;

        do {
            array.add(new Vector2(v1));
            e2 = err * 2;
            if (e2 > -dy) {
                err -= dy;
                v1.x += sx;
            }
            if (e2 < dx) {
                err += dx;
                v1.y += sy;
            }
        } while (v1.x != v2.x && v1.y != v2.y);

        for (Vector2 v : array) {
            if (!Box2dGenerator.checkCollision(v.x,v.y)) {
                return false;
            }
        }
        return true;
    }

    private float distance() {
        return Vector2.dst(tankPosition.x * MyGdxGame.PPM, tankPosition.y * MyGdxGame.PPM,
                tbody.getPosition().x * MyGdxGame.PPM, tbody.getPosition().y * MyGdxGame.PPM);
    }

    public void setVelocity() {
        if (queue.size == 0) return;
        Node nextNode = queue.first();
        angle = MathUtils.atan2(nextNode.tilePos.y - tbody.getPosition().y * MyGdxGame.PPM,
                                nextNode.tilePos.x - tbody.getPosition().x * MyGdxGame.PPM);
        tbody.setLinearVelocity((float) Math.cos(angle) * 1.5f, (float) Math.sin(angle) * 1.5f);
    }

    private void nextNode() {
        if (queue.size > 0) {
            this.currentNode = queue.first();
            queue.removeFirst();
        }
        if (queue.size != 0) {
            setVelocity();
        } else {
            tbody.setLinearVelocity(Vector2.Zero);
        }
    }

    public boolean getIsAlive() {
        return isAlive;
    }

    public void setAlive(boolean alive) {
        isAlive = alive;
    }


}

