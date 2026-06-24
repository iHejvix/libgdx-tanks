package com.hejvix.tanks;

import com.badlogic.gdx.ai.pfa.Connection;
import com.badlogic.gdx.ai.pfa.DefaultGraphPath;
import com.badlogic.gdx.ai.pfa.GraphPath;
import com.badlogic.gdx.ai.pfa.indexed.IndexedAStarPathFinder;
import com.badlogic.gdx.ai.pfa.indexed.IndexedGraph;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;


public class Graph implements IndexedGraph<Node> {
    public NodeHeuristic nodeHeuristic = new NodeHeuristic();
    Array<Node> nodes = new Array<>();
    Array<Point> points = new Array<>();
    ObjectMap<Node, Array<Connection<Node>>> map = new ObjectMap<>();
    private int lastNodeIndex = 0;



    public void add(Node node) {
        node.setIndex(lastNodeIndex);
        lastNodeIndex++;
        nodes.add(node);
    }

    public void connect(Node node1, Node node2) {
        Point point = new Point(node1, node2);
        if(!map.containsKey(node1)) {
            map.put(node1, new Array<>());
        }
        map.get(node1).add(point);
        points.add(point);
    }

    public GraphPath<Node> findPath(Node start, Node end) {
        GraphPath<Node> graphPath = new DefaultGraphPath<>();
        new IndexedAStarPathFinder<>(this).searchNodePath(start, end, nodeHeuristic, graphPath);
        return graphPath;

    }

    @Override
    public int getIndex(Node node) {
        return node.index;
    }

    @Override
    public int getNodeCount() {
        return lastNodeIndex;
    }

    @Override
    public Array<Connection<Node>> getConnections(Node node) {
        if(map.containsKey(node)){
            return map.get(node);
        }
        return new Array<>(0);
    }
}
