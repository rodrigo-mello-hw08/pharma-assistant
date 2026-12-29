package api.catalog.service;

import api.catalog.domain.Product;
import api.catalog.exception.RegistroNaoEncontradoException;
import api.catalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository products;
    private final UserService users;

    public List<Product> list(Long userId) {
        users.requireUser(userId);
        return products.findAll(Sort.by("id"));
    }

    public List<Product> search(Long userId, String term) {
        users.requireUser(userId);
        return products.findByNameContainingIgnoreCaseOrderByIdAsc(term);
    }

    public Product get(Long userId, Long id) {
        users.requireUser(userId);
        return products.findById(id).orElseThrow(() -> new RegistroNaoEncontradoException("Produto não encontrado."));
    }
}
