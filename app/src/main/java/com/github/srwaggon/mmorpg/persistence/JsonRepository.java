package com.github.srwaggon.mmorpg.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Stream;

public class JsonRepository<T, ID> implements Repository<T, ID> {
  private final ObjectMapper objectMapper;
  private final Class<T> entityType;
  private final Function<T, ID> idExtractor;
  private final Path entityDirectory;
  private final Map<ID, String> relativeDirectoriesById = new ConcurrentHashMap<>();

  public JsonRepository(
      ObjectMapper objectMapper,
      Path rootDirectory,
      Class<T> entityType,
      Function<T, ID> idExtractor
  ) {
    this.objectMapper = objectMapper;
    this.entityType = entityType;
    this.idExtractor = idExtractor;
    this.entityDirectory = rootDirectory.resolve(entityType.getSimpleName()).normalize();
    indexExistingDirectories();
  }

  public String relativeDirectoryOf(ID id) {
    if (id == null) {
      return "";
    }
    return relativeDirectoriesById.getOrDefault(id, "");
  }

  @Override
  public T save(T entity) {
    ID id = requireValidId(entity);
    String existingDirectory = relativeDirectoriesById.getOrDefault(id, "");
    return saveInDirectory(entity, existingDirectory);
  }

  public T saveInDirectory(T entity, String relativeDirectory) {
    ID id = requireValidId(entity);
    String normalizedDirectory = normalizeRelativeDirectory(relativeDirectory);
    Path targetDirectory = resolveSubdirectory(normalizedDirectory);
    Path targetFile = resolveEntityFile(targetDirectory, id);

    try {
      Files.createDirectories(targetDirectory);
      Path tempFile = Files.createTempFile(targetDirectory, "save-", ".tmp");
      objectMapper.writeValue(tempFile.toFile(), entity);
      Files.move(tempFile, targetFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
      relativeDirectoriesById.put(id, normalizedDirectory);
      return entity;
    } catch (IOException exception) {
      throw new UncheckedIOException("Failed to save entity " + id, exception);
    }
  }

  @Override
  public Optional<T> findById(ID id) {
    if (id == null) {
      return Optional.empty();
    }
    String knownDirectory = relativeDirectoriesById.get(id);
    if (knownDirectory != null) {
      Path candidate = resolveEntityFile(resolveSubdirectory(knownDirectory), id);
      if (Files.exists(candidate)) {
        return Optional.of(readAndIndexFile(candidate));
      }
    }
    return findFileRecursively(id).map(this::readAndIndexFile);
  }

  @Override
  public List<T> findAll() {
    if (!Files.exists(entityDirectory)) {
      return List.of();
    }
    try (Stream<Path> paths = Files.walk(entityDirectory)) {
      return paths
          .filter(Files::isRegularFile)
          .filter(path -> path.toString().endsWith(".json"))
          .sorted()
          .map(this::readAndIndexFile)
          .toList();
    } catch (IOException exception) {
      throw new UncheckedIOException("Failed to list entities in " + entityDirectory, exception);
    }
  }

  @Override
  public void delete(T entity) {
    ID id = idExtractor.apply(entity);
    if (id != null) {
      deleteById(id);
    }
  }

  public void deleteById(ID id) {
    String knownDirectory = relativeDirectoriesById.remove(id);
    if (knownDirectory != null) {
      deleteFile(resolveEntityFile(resolveSubdirectory(knownDirectory), id));
      return;
    }
    findFileRecursively(id).ifPresent(this::deleteFile);
  }

  @Override
  public void deleteAll() {
    relativeDirectoriesById.clear();
    if (!Files.exists(entityDirectory)) {
      return;
    }
    try (Stream<Path> paths = Files.walk(entityDirectory)) {
      paths.sorted(Comparator.reverseOrder())
          .filter(path -> !path.equals(entityDirectory))
          .forEach(this::deleteFile);
    } catch (IOException exception) {
      throw new UncheckedIOException("Failed to clear directory " + entityDirectory, exception);
    }
  }

  private void indexExistingDirectories() {
    if (!Files.exists(entityDirectory)) {
      return;
    }
    try (Stream<Path> paths = Files.walk(entityDirectory)) {
      paths.filter(Files::isRegularFile)
          .filter(path -> path.toString().endsWith(".json"))
          .forEach(this::readAndIndexFile);
    } catch (IOException exception) {
      throw new UncheckedIOException("Failed to index entity directory: " + entityDirectory, exception);
    }
  }

  private T readAndIndexFile(Path filePath) {
    try {
      T entity = objectMapper.readValue(filePath.toFile(), entityType);
      ID id = idExtractor.apply(entity);
      if (id != null) {
        Path parent = filePath.getParent();
        String relativeDirectory = (parent == null || parent.equals(entityDirectory))
            ? ""
            : normalizeRelativeDirectory(entityDirectory.relativize(parent).toString());
        relativeDirectoriesById.put(id, relativeDirectory);
      }
      return entity;
    } catch (IOException exception) {
      throw new UncheckedIOException("Failed to read JSON file: " + filePath, exception);
    }
  }

  private Optional<Path> findFileRecursively(ID id) {
    if (!Files.exists(entityDirectory)) {
      return Optional.empty();
    }
    String expectedFileName = validateRawId(id) + ".json";
    try (Stream<Path> paths = Files.walk(entityDirectory)) {
      return paths
          .filter(Files::isRegularFile)
          .filter(path -> path.getFileName().toString().equals(expectedFileName))
          .findFirst();
    } catch (IOException exception) {
      throw new UncheckedIOException("Failed to search for entity " + id, exception);
    }
  }

  private ID requireValidId(T entity) {
    ID id = idExtractor.apply(entity);
    if (id == null) {
      throw new IllegalArgumentException("Cannot save entity with null ID: " + entityType.getSimpleName());
    }
    return id;
  }

  private String validateRawId(ID id) {
    String rawId = id.toString();
    if (!rawId.matches("[a-zA-Z0-9_-]+")) {
      throw new IllegalArgumentException("Invalid entity ID format: " + rawId);
    }
    return rawId;
  }

  private String normalizeRelativeDirectory(String relativeDirectory) {
    if (relativeDirectory == null || relativeDirectory.isBlank()) {
      return "";
    }
    return relativeDirectory.replace('\\', '/').replaceAll("^/+|/+$", "");
  }

  private Path resolveSubdirectory(String normalizedRelativeDirectory) {
    if (normalizedRelativeDirectory.isEmpty()) {
      return entityDirectory;
    }
    Path resolved = entityDirectory.resolve(normalizedRelativeDirectory).normalize();
    if (!resolved.startsWith(entityDirectory)) {
      throw new SecurityException("Resolved directory escapes entity directory: " + resolved);
    }
    return resolved;
  }

  private Path resolveEntityFile(Path targetDirectory, ID id) {
    String rawId = validateRawId(id);
    Path resolved = targetDirectory.resolve(rawId + ".json").normalize();
    if (!resolved.startsWith(targetDirectory)) {
      throw new SecurityException("Resolved path escapes entity directory: " + resolved);
    }
    return resolved;
  }

  private void deleteFile(Path filePath) {
    try {
      Files.deleteIfExists(filePath);
    } catch (IOException exception) {
      throw new UncheckedIOException("Failed to delete file: " + filePath, exception);
    }
  }
}
