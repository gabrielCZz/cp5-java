package br.com.fiap.produtosms.controller;

import br.com.fiap.produtosms.dto.ProdutoDto;
import br.com.fiap.produtosms.service.ProdutoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.NoSuchElementException;
import java.util.UUID;

@Controller
@RequestMapping("/produtos")
public class ProdutoController extends CommonController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("produtos", ProdutoDto.from(produtoService.findAll()));
        return "produtos";
    }

    @GetMapping("/novo")
    public String novo() {
        return "redirect:/produtos/detalhe/" + UUID.randomUUID();
    }

    @GetMapping("/detalhe/{codigo}")
    public String detalhe(@PathVariable("codigo") UUID codigo, Model model) {
        ProdutoDto produto;
        try {
            produto = ProdutoDto.from(produtoService.findByCodigo(codigo));
        } catch (NoSuchElementException e) {
            produto = ProdutoDto.empty(codigo);
        }

        model.addAttribute("produto", produto);
        return "detalhe-produto";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute ProdutoDto produto) {
        produtoService.saveOrUpdate(produto.toEntity());
        return "redirect:/produtos";
    }

    @DeleteMapping("/{codigo}")
    public String delete(@PathVariable("codigo") UUID codigo) {
        produtoService.deleteByCodigo(codigo);
        return "redirect:/produtos";
    }
}
