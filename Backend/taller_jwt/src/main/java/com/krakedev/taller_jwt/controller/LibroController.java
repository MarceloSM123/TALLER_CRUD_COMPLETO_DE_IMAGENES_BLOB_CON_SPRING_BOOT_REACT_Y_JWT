package com.krakedev.taller_jwt.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.krakedev.taller_jwt.entidades.Libro;
import com.krakedev.taller_jwt.repositories.LibroRepository;

@RestController
@RequestMapping("/auth/libros")
@CrossOrigin(origins = "http://localhost:5173")
public class LibroController {
    private final LibroRepository libroRepository;

    public LibroController(LibroRepository libroRepository) {
        super();
        this.libroRepository = libroRepository;
    }

    
    @PostMapping("/registrar")
    public ResponseEntity<?> registrarLibro(
            @RequestParam("file") MultipartFile file,
            @RequestParam("titulo") String titulo,
            @RequestParam("autor") String autor) {
        try {
            Libro libro = new Libro();
            libro.setTitulo(titulo);
            libro.setAutor(autor);
            libro.setMimeType(file.getContentType());
            libro.setFoto(file.getBytes());
            libroRepository.save(libro);
            return ResponseEntity.status(HttpStatus.CREATED).body("Libro registrado con éxito");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al procesar el archivo: " + e.getMessage());
        }
    }

   
    @GetMapping
    public ResponseEntity<?> listarLibros() {
        List<Libro> lista = libroRepository.findAll();
        for (Libro l : lista) {
            l.setFoto(null);
        }
        return ResponseEntity.ok(lista);
    }

  
    @GetMapping("/{id}/foto")
    public ResponseEntity<byte[]> obtenerFoto(@PathVariable Integer id) {
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Libro no encontrado"));
        String mimeType = libro.getMimeType();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(mimeType));
        return new ResponseEntity<>(libro.getFoto(), headers, HttpStatus.OK);
    }

    
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarLibro(
            @PathVariable Integer id,
            @RequestParam("titulo") String titulo,
            @RequestParam("autor") String autor,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        try {
            Optional<Libro> optional = libroRepository.findById(id);
            if (!optional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Libro no encontrado");
            }

            Libro libro = optional.get();
            libro.setTitulo(titulo);
            libro.setAutor(autor);

            if (file != null && !file.isEmpty()) {
                libro.setMimeType(file.getContentType());
                libro.setFoto(file.getBytes());
            }

            libroRepository.save(libro);
            return ResponseEntity.ok("Libro actualizado con éxito");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al actualizar: " + e.getMessage());
        }
    }

    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarLibro(@PathVariable Integer id) {
        try {
            if (!libroRepository.existsById(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Libro no encontrado");
            }
            libroRepository.deleteById(id);
            return ResponseEntity.ok("Libro eliminado con éxito");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al eliminar: " + e.getMessage());
        }
    }
}