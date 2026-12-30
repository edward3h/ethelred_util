/* (C) 2026 */
package org.ethelred.util.task;

import groovy.json.JsonSlurper;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.gradle.api.DefaultTask;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.DisableCachingByDefault;

/** Rewrites the tag list used by {@link EdhlFacadeGenerator} from W3C webref element data. */
@DisableCachingByDefault(because = "Reads a remote resource which can change at any time")
public abstract class EdhlTagsUpdater extends DefaultTask {
    // webref does not record which elements are void.
    // https://html.spec.whatwg.org/multipage/syntax.html#void-elements
    private static final Set<String> VOID_ELEMENTS = Set.of(
            "area", "base", "br", "col", "embed", "hr", "img", "input", "link", "meta", "source", "track", "wbr");

    @Input
    public abstract Property<String> getSource();

    @OutputFile
    public abstract RegularFileProperty getTags();

    public EdhlTagsUpdater() {
        // the remote content is not a declared input, so always run when asked
        getOutputs().upToDateWhen(task -> false);
    }

    @TaskAction
    public void execute() throws IOException {
        String json;
        try (var stream = URI.create(getSource().get()).toURL().openStream()) {
            json = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
        var root = (Map<?, ?>) new JsonSlurper().parseText(json);
        var names = new ArrayList<String>();
        for (var item : (List<?>) root.get("elements")) {
            var element = (Map<?, ?>) item;
            if (!Boolean.TRUE.equals(element.get("obsolete"))) {
                names.add((String) element.get("name"));
            }
        }
        // guards against a change in the data format silently emptying or damaging the list
        if (!names.containsAll(VOID_ELEMENTS)) {
            throw new IllegalStateException(
                    "Expected elements are missing from " + getSource().get());
        }
        var lines = names.stream()
                .map(name -> VOID_ELEMENTS.contains(name) ? name + ",void" : name)
                .toList();
        Files.write(getTags().get().getAsFile().toPath(), lines, StandardCharsets.UTF_8);
    }
}
