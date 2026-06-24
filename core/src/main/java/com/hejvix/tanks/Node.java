package com.hejvix.tanks;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Vector2;

public class Node {
    Vector2 tilePos;
    public int index;
    BitmapFont font;
    BitmapFont bitmap = new BitmapFont();

    public Node(Vector2 tilePos) {
        this.tilePos = tilePos;
        font = new BitmapFont();
    }

    public void setIndex(int index) {
        this.index = index;
    }

}
