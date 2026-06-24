package com.hejvix.tanks;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapLayers;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TiledMapTileSet;
import com.badlogic.gdx.maps.tiled.tiles.StaticTiledMapTile;
import com.badlogic.gdx.math.Rectangle;

import java.util.Random;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import com.badlogic.gdx.math.GridPoint2;

public class MapGenerator {
    public static final int MAP_WIDTH = 50;
    public static final int MAP_HEIGHT = 50;
    public static boolean[][] grid;

    public static TiledMap generateMap() {
        TiledMap map = new TiledMap();
        MapLayers layers = map.getLayers();

        TiledMapTileLayer tileLayer = new TiledMapTileLayer(MAP_WIDTH, MAP_HEIGHT, 64, 64);
        layers.add(tileLayer);

        Texture tilesetTexture = new Texture(Gdx.files.internal("tileset.png"));
        TextureRegion[][] split = TextureRegion.split(tilesetTexture, 64, 64);

        StaticTiledMapTile floorTile = new StaticTiledMapTile(split[1][1]);
//        StaticTiledMapTile floorTile = new StaticTiledMapTile(split[0][0]);
        StaticTiledMapTile wallTile = new StaticTiledMapTile(split[1][4]);

        grid = new boolean[MAP_WIDTH][MAP_HEIGHT];

        Random random = new Random();
        for (int x = 0; x < MAP_WIDTH; x++) {
            for (int y = 0; y < MAP_HEIGHT; y++) {
                if (x == 0 || x == MAP_WIDTH - 1 || y == 0 || y == MAP_HEIGHT - 1) {
                    grid[x][y] = true; // borders
                } else {
                    grid[x][y] = random.nextFloat() < 0.45f;
                }
            }
        }

        for (int i = 0; i < 5; i++) {
            boolean[][] nextGrid = new boolean[MAP_WIDTH][MAP_HEIGHT];
            for (int x = 0; x < MAP_WIDTH; x++) {
                for (int y = 0; y < MAP_HEIGHT; y++) {
                    int neighborWalls = countWalls(x, y);
                    if (grid[x][y]) {
                        nextGrid[x][y] = neighborWalls >= 3;
                    } else {
                        nextGrid[x][y] = neighborWalls >= 5;
                    }
                    if (x == 0 || x == MAP_WIDTH - 1 || y == 0 || y == MAP_HEIGHT - 1) {
                        nextGrid[x][y] = true;
                    }
                }
            }
            grid = nextGrid;
        }

        processMapRegions();

        // Add blocks layer for box2d
        com.badlogic.gdx.maps.MapLayer blockLayer = new com.badlogic.gdx.maps.MapLayer();
        blockLayer.setName("block");
        layers.add(blockLayer);

        for (int x = 0; x < MAP_WIDTH; x++) {
            for (int y = 0; y < MAP_HEIGHT; y++) {
                TiledMapTileLayer.Cell cell = new TiledMapTileLayer.Cell();
                if (grid[x][y]) {
                    cell.setTile(wallTile);
                    RectangleMapObject rectObj = new RectangleMapObject(x * 64f, y * 64f, 64f, 64f);
                    blockLayer.getObjects().add(rectObj);
                } else {
                    cell.setTile(floorTile);
                }
                tileLayer.setCell(x, y, cell);
            }
        }

        return map;
    }

    private static int countWalls(int x, int y) {
        int count = 0;
        for (int nx = x - 1; nx <= x + 1; nx++) {
            for (int ny = y - 1; ny <= y + 1; ny++) {
                if (nx == x && ny == y) continue;
                if (nx < 0 || nx >= MAP_WIDTH || ny < 0 || ny >= MAP_HEIGHT) {
                    count++;
                } else if (grid[nx][ny]) {
                    count++;
                }
            }
        }
        return count;
    }

    private static void processMapRegions() {
        boolean[][] visited = new boolean[MAP_WIDTH][MAP_HEIGHT];
        List<List<GridPoint2>> regions = new ArrayList<>();

        for (int x = 0; x < MAP_WIDTH; x++) {
            for (int y = 0; y < MAP_HEIGHT; y++) {
                if (!grid[x][y] && !visited[x][y]) {
                    List<GridPoint2> newRegion = getRegion(x, y, visited);
                    regions.add(newRegion);
                }
            }
        }

        if (regions.size() > 0) {
            List<GridPoint2> largestRegion = regions.get(0);
            for (List<GridPoint2> region : regions) {
                if (region.size() > largestRegion.size()) {
                    largestRegion = region;
                }
            }

            for (List<GridPoint2> region : regions) {
                if (region != largestRegion) {
                    for (GridPoint2 tile : region) {
                        grid[tile.x][tile.y] = true;
                    }
                }
            }
        }
    }

    private static List<GridPoint2> getRegion(int startX, int startY, boolean[][] visited) {
        List<GridPoint2> tiles = new ArrayList<>();
        Queue<GridPoint2> queue = new LinkedList<>();
        queue.add(new GridPoint2(startX, startY));
        visited[startX][startY] = true;

        while (!queue.isEmpty()) {
            GridPoint2 tile = queue.poll();
            tiles.add(tile);

            for (int x = tile.x - 1; x <= tile.x + 1; x++) {
                for (int y = tile.y - 1; y <= tile.y + 1; y++) {
                    if (x == tile.x || y == tile.y) {
                        if (x >= 0 && x < MAP_WIDTH && y >= 0 && y < MAP_HEIGHT) {
                            if (!visited[x][y] && !grid[x][y]) {
                                visited[x][y] = true;
                                queue.add(new GridPoint2(x, y));
                            }
                        }
                    }
                }
            }
        }
        return tiles;
    }
}
