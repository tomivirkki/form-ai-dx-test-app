package com.example.formai.support;

import java.util.List;
import java.util.Locale;

/**
 * Stand-in for a real backend service. The project list is intentionally large
 * so the form does not load all of it into the AI up front — the assistant
 * searches it instead (see Task 3).
 */
public class ProjectService {

    private static final List<Project> PROJECTS = List.of(
            new Project("Helsinki Harbour Redesign"),
            new Project("Tampere Tram Extension"),
            new Project("Oulu Data Center"),
            new Project("Turku Archipelago Ferry"),
            new Project("Espoo Metro Phase 2"),
            new Project("Vantaa Airport Terminal"),
            new Project("Lahti Sports Arena"),
            new Project("Jyväskylä University Campus"),
            new Project("Kuopio Hospital Wing"),
            new Project("Rovaniemi Tourism Portal"),
            new Project("Customer Onboarding 2026"),
            new Project("Internal Tooling Refresh"),
            new Project("Mobile App Rewrite"),
            new Project("Billing Platform Migration"),
            new Project("Marketing Site Relaunch"));

    /**
     * Returns up to {@code limit} projects whose name matches {@code filter}
     * (case-insensitive substring match). An empty or {@code null} filter
     * returns the first projects.
     */
    public List<Project> search(String filter, int limit) {
        return search(filter, 0, limit);
    }

    /**
     * Paginated variant: skips {@code offset} matches and returns up to
     * {@code limit} of the rest. Used by the combo box's lazy data provider,
     * which fetches one page at a time as the user scrolls.
     */
    public List<Project> search(String filter, int offset, int limit) {
        var stream = PROJECTS.stream();
        if (filter != null && !filter.isBlank()) {
            var needle = filter.toLowerCase(Locale.ROOT);
            stream = stream.filter(
                    p -> p.name().toLowerCase(Locale.ROOT).contains(needle));
        }
        return stream.skip(offset).limit(limit).toList();
    }

    /**
     * Looks up a project by its exact name, or returns {@code null} if none
     * matches. Used as the label-to-value converter for {@code valueOptions}.
     */
    public Project findByName(String name) {
        return PROJECTS.stream().filter(p -> p.name().equals(name)).findFirst()
                .orElse(null);
    }

    public List<Project> all() {
        return PROJECTS;
    }
}
