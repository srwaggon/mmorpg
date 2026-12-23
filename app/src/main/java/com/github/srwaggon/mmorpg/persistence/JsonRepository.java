package com.github.srwaggon.mmorpg.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class JsonRepository<T extends Identifiable<ID>, ID> implements Repository<T, ID> {
  private final ObjectMapper objectMapper;
  private final Class<T> entityType;
  private final Path entityDirectory;

  public JsonRepository(ObjectMapper objectMapper, Path rootDirectory, Class<T> entityType) {
    this.objectMapper = objectMapper;
    this.entityType = entityType;
    this.entityDirectory = rootDirectory.resolve(entityType.getSimpleName()).normalize();
  }

  @Override
  public T save(T entity) {
    if (entity.getId() == null) {
      throw new IllegalArgumentException("Cannot save entity with null ID: " + entityType.getSimpleName());
    }
    Path targetFile = resolveEntityFile(entity.getId());
    try {
      Files.createDirectories(entityDirectory);
      Path tempFile = Files.createTempFile(entityDirectory, "save-", ".tmp");
      objectMapper.writeValue(tempFile.toFile(), entity);
      Files.move(tempFile, targetFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
      return entity;
    } catch (IOException exception) {
      throw new UncheckedIOException("Failed to save entity " + entity.getId(), exception);
    }
  }

  @Override
  public Optional<T> findById(ID id) {
    Path targetFile = resolveEntityFile(id);
    if (!Files.exists(targetFile)) {
      return Optional.empty();
    }
    return Optional.of(readFile(targetFile));
  }

  @Override
  public List<T> findAll() {
    if (!Files.exists(entityDirectory)) {
      return List.of();
    }
    try (Stream<Path> paths = Files.list(entityDirectory)) {
      return paths
          .filter(path -> path.toString().endsWith(".json"))
          .map(this::readFile)
          .toList();
    } catch (IOException exception) {
      throw new UncheckedIOException("Failed to list entities in " + entityDirectory, exception);
    }
  }

  @Override
  public void delete(T entity) {
    if (entity.getId() != null) {
      deleteById(entity.getId());
    }
  }

  public void deleteById(ID id) {
    try {
      Files.deleteIfExists(resolveEntityFile(id));
    } catch (IOException exception) {
      throw new UncheckedIOException("Failed to delete entity " + id, exception);
    }
  }

  @Override
  public void deleteAll() {
    if (!Files.exists(entityDirectory)) {
      return;
    }
    try (Stream<Path> paths = Files.list(entityDirectory)) {
      paths.filter(path -> path.toString().endsWith(".json"))
          .forEach(this::deleteFile);
    } catch (IOException exception) {
      throw new UncheckedIOException("Failed to clear directory " + entityDirectory, exception);
    }
  }

  private T readFile(Path filePath) {
    try {
      return objectMapper.readValue(filePath.toFile(), entityType);
    } catch (IOException exception) {
      throw new UncheckedIOException("Failed to read JSON file: " + filePath, exception);
    }
  }

  private void deleteFile(Path filePath) {
    try {
      Files.deleteIfExists(filePath);
    } catch (IOException exception) {
      throw new UncheckedIOException("Failed to delete file: " + filePath, exception);
    }
  }

  private Path resolveEntityFile(ID id) {
    String rawId = id.toString();
    if (!rawId.matches("[a-zA-Z0-9_-]+")) {
      throw new IllegalArgumentException("Invalid entity ID format: " + rawId);
    }
    Path resolved = entityDirectory.resolve(rawId + ".json").normalize();
    if (!resolved.startsWith(entityDirectory)) {
      throw new SecurityException("Resolved path escapes entity directory: " + resolved);
    }
    return resolved;
  }
}
