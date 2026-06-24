package com.hejvix.tanks;

import com.badlogic.gdx.ai.pfa.Heuristic;
import com.badlogic.gdx.math.Vector2;

public class NodeHeuristic implements Heuristic<Node> {
    @Override
    public float estimate(Node node, Node n1) {
        return Vector2.dst(node.tilePos.x, node.tilePos.y, n1.tilePos.x, n1.tilePos.y);
    }
}
