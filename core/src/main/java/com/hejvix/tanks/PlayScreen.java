package com.hejvix.tanks;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.hejvix.tanks.collision.CollisionManager;


import java.util.ArrayList;
import java.util.Random;

public class PlayScreen implements Screen {

    private final MyGdxGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;
    private final Hud hud;
    private final World world;
    private final Box2DDebugRenderer debugRenderer; // if I want debug line
    private final Tank tank1;
    private final Vector2 position;
    private float count = 0;
    private final ArrayList<Entity> entities = new ArrayList<>();
    private final Graph graph;
    private final PauseMenu pauseMenu;
    private final EndMenu endMenu;
    private float accumulator = 0;
    private static final float TIME_STEP = 1 / 60f;
    private Vector2 currentPosition = new Vector2();
    private final Array<Entity> toDestroy = new Array<>();
    private ShapeRenderer shapeRenderer = new ShapeRenderer();

    PlayScreen(MyGdxGame game, int hpEntity, int numberEntities, int hpPlayer) {
        this.game = game;
        position = new Vector2(0, 0);

        // Inicjalizacja kamery i viewportu
        camera = new OrthographicCamera();
        viewport = new ExtendViewport(1280 / MyGdxGame.PPM, 720 / MyGdxGame.PPM, camera);
        camera.position.set(1024 / 2f / MyGdxGame.PPM, 1024 / 2f / MyGdxGame.PPM, 0);

        // Inicjalizacja mapy i renderer'a
        map = MapGenerator.generateMap();
        renderer = new OrthogonalTiledMapRenderer(map, 1 / MyGdxGame.PPM);

        // Inicjalizacja świata fizycznego i debug renderer'a
        world = new World(Vector2.Zero, false); // it could be true for improve performance
        debugRenderer = new Box2DDebugRenderer();
        new Box2dGenerator(world, map);
        // Inicjalizacja grafu i entity
        graph = new Graph();

        Node[][] nodeGrid = new Node[MapGenerator.MAP_WIDTH][MapGenerator.MAP_HEIGHT];
        for (int x = 0; x < MapGenerator.MAP_WIDTH; x++) {
            for (int y = 0; y < MapGenerator.MAP_HEIGHT; y++) {
                if (!MapGenerator.grid[x][y]) {
                    Node n = new Node(new Vector2(x * MyGdxGame.TILE_SIZE + MyGdxGame.TILE_SIZE / 2, y * MyGdxGame.TILE_SIZE + MyGdxGame.TILE_SIZE / 2));
                    graph.add(n);
                    n.index = graph.nodes.indexOf(n, true);
                    nodeGrid[x][y] = n;
                }
            }
        }
        
        for (int x = 0; x < MapGenerator.MAP_WIDTH; x++) {
            for (int y = 0; y < MapGenerator.MAP_HEIGHT; y++) {
                if (nodeGrid[x][y] != null) {
                    if (x > 0 && nodeGrid[x - 1][y] != null) {
                        graph.connect(nodeGrid[x][y], nodeGrid[x - 1][y]);
                    }
                    if (x < MapGenerator.MAP_WIDTH - 1 && nodeGrid[x + 1][y] != null) {
                        graph.connect(nodeGrid[x][y], nodeGrid[x + 1][y]);
                    }
                    if (y > 0 && nodeGrid[x][y - 1] != null) {
                        graph.connect(nodeGrid[x][y], nodeGrid[x][y - 1]);
                    }
                    if (y < MapGenerator.MAP_HEIGHT - 1 && nodeGrid[x][y + 1] != null) {
                        graph.connect(nodeGrid[x][y], nodeGrid[x][y + 1]);
                    }
                }
            }
        }

        // Pula wolnych miejsc do spawnu
        Array<Node> availableSpawns = new Array<>(graph.nodes);
        availableSpawns.shuffle();

        Node playerSpawn = availableSpawns.pop();
        tank1 = new Tank(world, hpPlayer, game.assetManager, playerSpawn.tilePos.x, playerSpawn.tilePos.y);

        for (int i = 0; i < numberEntities; i++) {
            if (availableSpawns.size > 0) {
                Node enemySpawn = availableSpawns.pop();
                entities.add(new Entity(world, enemySpawn, graph, hpEntity, game.assetManager));
            }
        }

        // Inicjalizacja sceny menu
        pauseMenu = new PauseMenu(game, hpEntity, numberEntities, hpPlayer);
        endMenu = new EndMenu(game, hpEntity, numberEntities, hpPlayer);

        // Inicjalizacja HUD
        hud = new Hud(game.batch, entities);

        world.setContactListener(new CollisionManager(world, entities, endMenu, toDestroy));
    }



    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        update(delta);
        renderer.render();
        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();
        tank1.draw(game.batch);
        tank1.render(game.batch);

        for (Entity e : entities) {
            if (e.getIsAlive()) {
                e.render(game.batch);
            }
        }
        game.batch.end();

//        shapeRenderer.setProjectionMatrix(hud.stage.getCamera().combined); todo
//        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
//        shapeRenderer.setColor(Color.BLACK);
//        for (Node n : graph.nodes) {
//            shapeRenderer.circle(n.tilePos.x, n.tilePos.y, 5);
//        }
//        shapeRenderer.end();
        debugRenderer.render(world, camera.combined);
        hud.stage.draw();
        hud.renderMinimap(tank1.tbody.getPosition().x * MyGdxGame.PPM, tank1.tbody.getPosition().y * MyGdxGame.PPM, entities);
        pauseMenu.render(delta);
        endMenu.render();
    }

    private void update(float delta) {
        accumulator += delta;

        while (accumulator >= TIME_STEP) {
            world.step(TIME_STEP, 6, 2);
            accumulator -= TIME_STEP;
        }

        inputUpdate(delta);
        hud.update(tank1.tbody.getPosition().x * MyGdxGame.PPM,
                tank1.tbody.getPosition().y * MyGdxGame.PPM, entities, tank1.getHp());
        tank1.update(delta);

        if (!world.isLocked() && !toDestroy.isEmpty()) {
            for (Entity e : toDestroy) {
                e.destroyEntity();
            }

            toDestroy.clear();
        }

        setNewGoal();
        updateEntities(delta);

//        for (Entity e : entities) {
//            if (e.tbody.getLinearVelocity() != Vector2.Zero) {
//                for (Entity entity : entities) {
//                    if (e.isDrive && entity.isDrive && e.tbody != entity.tbody && e.tbody.getPosition().x * MyGdxGame.PPM +
//                            MyGdxGame.TEST >= entity.tbody.getPosition().x * MyGdxGame.PPM
//                            && e.tbody.getPosition().x * MyGdxGame.PPM - MyGdxGame.TEST <= entity.tbody.getPosition().x * MyGdxGame.PPM
//                            && e.tbody.getPosition().y * MyGdxGame.PPM + MyGdxGame.TEST >= entity.tbody.getPosition().y * MyGdxGame.PPM
//                            && e.tbody.getPosition().y * MyGdxGame.PPM - MyGdxGame.TEST <= entity.tbody.getPosition().y * MyGdxGame.PPM) {
//                        e.tbody.setLinearVelocity(Vector2.Zero);
//                        e.isDrive = false;
//
//                        for (int i = 0; i < entities.size(); i++) {
//                            System.out.println((i+1) + " " + entities.get(i).isDrive);
//                        }
//                    } else if (!e.isDrive && !entity.isDrive && e.tbody != entity.tbody && (e.tbody.getPosition().x * MyGdxGame.PPM +
//                            MyGdxGame.DISTANCE >= entity.tbody.getPosition().x * MyGdxGame.PPM
//                            && e.tbody.getPosition().y * MyGdxGame.PPM + MyGdxGame.DISTANCE >= entity.tbody.getPosition().y * MyGdxGame.PPM))  {
//                        e.isDrive = true;
//                    }
//                }
//            }
//        }
        if (pauseMenu.isMenuVisible()) {
            for (Entity e : entities) {
                e.tbody.setLinearVelocity(Vector2.Zero);
            }
        }

        camera.position.set(tank1.tbody.getPosition().x, tank1.tbody.getPosition().y, 0);
        camera.update();
        renderer.setView(camera);
    }

    private void updateEntities(float delta) {
        for (Entity bot : entities) {
            bot.setTankPosition(tank1.tbody.getPosition());

            if (bot.getIsAlive()) {
                bot.update(delta);
            }
//            for (Entity otherBot : entities) {
//                if (bot != otherBot) {
//                    calculateRepulsionForce(bot, otherBot);
//                }
//            }
        }
    }

    private void calculateRepulsionForce(Entity bot1, Entity bot2) {
        Vector2 direction = new Vector2(bot1.tbody.getPosition()).sub(bot2.tbody.getPosition());

        float distance = direction.len();
        boolean isMove = !bot1.tbody.getLinearVelocity().equals(Vector2.Zero) ||
                !bot2.tbody.getLinearVelocity().equals(Vector2.Zero);

        if (distance < bot1.getRadius() + bot2.getRadius() && isMove) {
            bot1.tbody.setLinearVelocity(Vector2.Zero);
        }
    }

    private void setNewGoal() {
        for (Node n : graph.nodes) {
            if (checkDistance(tank1.tbody.getPosition(), n.tilePos)) {
                currentPosition = n.tilePos;
                for (Entity e : entities) {
                    e.setGoal(n);
                }
            }
        }
    }

    private boolean checkDistance(Vector2 v1, Vector2 v2) {
        return v1.x * MyGdxGame.PPM >= v2.x
                && v1.x * MyGdxGame.PPM <= v2.x + MyGdxGame.TILE_SIZE
                && v1.y * MyGdxGame.PPM >= v2.y
                && v1.y * MyGdxGame.PPM <= v2.y + MyGdxGame.TILE_SIZE;
    }

    private void inputUpdate(float delta) {
        float rotationSpeed = 150f;
        tank1.tbody.setLinearVelocity(0, 0);
        position.x = (float) Math.sin(Math.toRadians(-tank1.getRotation()));
        position.y = (float) Math.cos(Math.toRadians(tank1.getRotation()));
        if (!pauseMenu.isMenuVisible()) {
            if (Gdx.input.isKeyPressed(Input.Keys.W)) {
                tank1.tbody.setLinearVelocity(position.x, position.y);
            }

            if (Gdx.input.isKeyPressed(Input.Keys.S)) {
                tank1.tbody.setLinearVelocity(-position.x, -position.y);
            }

            if (Gdx.input.isKeyPressed(Input.Keys.A)) {
                count += rotationSpeed * delta;
                tank1.tbody.setTransform(tank1.tbody.getPosition(), (float) Math.toRadians(count));
            }

            if (Gdx.input.isKeyPressed(Input.Keys.D)) {
                count -= rotationSpeed * delta;
                tank1.tbody.setTransform(tank1.tbody.getPosition(), (float) Math.toRadians(count));
            }

            if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                tank1.shotBall();
            }

            if (Gdx.input.isKeyPressed(Input.Keys.E)) {
                tank1.shotBall();
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            pauseMenu.toggleMenu();
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, false);
        camera.update();
        hud.stage.getViewport().update(width, height, true);


        if (pauseMenu.isMenuVisible()) {
            pauseMenu.getStage().getViewport().update(width, height, true);
        }
        if (endMenu.getIsVisible()) {
            endMenu.getStage().getViewport().update(width, height, true);
        }
    }

    @Override
    public void show() {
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
        tank1.dispose();
        for (Entity e : entities) {
            e.dispose();
        }
        map.dispose();
        renderer.dispose();
        world.dispose();
        hud.dispose();
        shapeRenderer.dispose();
        debugRenderer.dispose();
        pauseMenu.dispose();
    }

    public ArrayList<Entity> getEntities() {
        return entities;
    }

}


