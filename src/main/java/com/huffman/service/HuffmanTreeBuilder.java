package com.huffman.service;

import com.huffman.model.HuffmanNode;
import com.huffman.model.InternalNode;
import com.huffman.model.LeafNode;

import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Constructs the Huffman Tree from a frequency map and generates prefix codes.
 *
 * <h3>Algorithm</h3>
 * <ol>
 *   <li>Create a leaf node for each unique byte and insert into a min-heap (PriorityQueue).</li>
 *   <li>Repeatedly extract the two lowest-frequency nodes, combine them into an InternalNode,
 *       and re-insert until one root node remains.</li>
 *   <li>Traverse the tree to assign prefix bit-codes: left → '0', right → '1'.</li>
 * </ol>
 *
 * <p>Complexity: O(k log k) where k = number of unique byte values (max 256).</p>
 */
public class HuffmanTreeBuilder {

    /**
     * Builds the Huffman Tree from frequency data.
     *
     * @param frequencyMap byte → count mapping
     * @return root node of the Huffman Tree, or null if the map is empty
     */
    public HuffmanNode buildTree(Map<Byte, Integer> frequencyMap) {
        if (frequencyMap == null || frequencyMap.isEmpty()) {
            return null;
        }

        PriorityQueue<HuffmanNode> pq = new PriorityQueue<>();

        // Step 1: Initialize the priority queue with leaf nodes
        for (Map.Entry<Byte, Integer> entry : frequencyMap.entrySet()) {
            pq.offer(new LeafNode(entry.getKey(), entry.getValue()));
        }

        // Special case: only one unique symbol
        // We still need a valid tree so the encoding produces at least "0"
        if (pq.size() == 1) {
            HuffmanNode only = pq.poll();
            // Wrap it in an internal node so the root has a child
            return new InternalNode(only, new LeafNode((byte) 0, 0));
        }

        // Step 2: Build the tree bottom-up
        while (pq.size() > 1) {
            HuffmanNode left = pq.poll();
            HuffmanNode right = pq.poll();
            pq.offer(new InternalNode(left, right));
        }

        return pq.poll();
    }

    /**
     * Generates prefix codes by traversing the Huffman Tree.
     * Each byte is mapped to its bit-string (e.g., "010", "1101").
     *
     * @param root the root of the Huffman Tree
     * @return map from byte value to prefix code string
     */
    public Map<Byte, String> generateCodes(HuffmanNode root) {
        Map<Byte, String> codeMap = new HashMap<>();
        if (root == null) {
            return codeMap;
        }

        // Special case: tree is a single leaf (wrapped in internal node)
        if (root.isLeaf()) {
            codeMap.put(((LeafNode) root).getValue(), "0");
            return codeMap;
        }

        buildCodesRecursive(root, "", codeMap);
        return codeMap;
    }

    /**
     * Recursive DFS traversal: left → append '0', right → append '1'.
     */
    private void buildCodesRecursive(HuffmanNode node, String prefix, Map<Byte, String> codeMap) {
        if (node.isLeaf()) {
            LeafNode leaf = (LeafNode) node;
            // Edge case: if a leaf is the direct child of root in the single-symbol case
            codeMap.put(leaf.getValue(), prefix.isEmpty() ? "0" : prefix);
            return;
        }

        InternalNode internal = (InternalNode) node;
        buildCodesRecursive(internal.getLeft(), prefix + "0", codeMap);
        buildCodesRecursive(internal.getRight(), prefix + "1", codeMap);
    }

    /**
     * Prints the tree structure for debugging.
     */
    public void printTree(HuffmanNode node, String indent) {
        if (node == null) return;

        if (node.isLeaf()) {
            System.out.println(indent + node);
        } else {
            System.out.println(indent + node);
            InternalNode internal = (InternalNode) node;
            printTree(internal.getLeft(), indent + "  L─ ");
            printTree(internal.getRight(), indent + "  R─ ");
        }
    }
}
