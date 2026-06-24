package com.hejvix.tanks;

import com.badlogic.gdx.ai.pfa.Connection;
import com.badlogic.gdx.math.Vector2;


public class Point implements Connection<Node>{
    Node fromNode;
    Node toNode;
    float cost;
    public Point(Node fromNode, Node toNode) {
        this.fromNode = fromNode;
        this.toNode = toNode;
        cost = Vector2.dst(fromNode.tilePos.x, fromNode.tilePos.y, toNode.tilePos.x, toNode.tilePos.y);
    }

    @Override
    public float getCost() {
        return cost;
    }

    @Override
    public Node getFromNode() {
        return fromNode;
    }

    @Override
    public Node getToNode() {
        return toNode;
    }
}
