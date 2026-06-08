package com.example.formai.support;

import java.io.Serializable;

/**
 * Domain object for a project the expense can be billed to. Used as the item
 * type of the project combo box, so the form works with real objects rather
 * than bare strings — which is what makes the {@code valueOptions} label-to-
 * value converter necessary in Task 3.
 */
public record Project(String name) implements Serializable {
}
