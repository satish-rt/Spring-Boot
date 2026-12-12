package com.example.demo.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.example.demo.entities.Product;
import com.example.demo.entities.Restaurant;
import com.example.demo.repositories.ProductRepository;
import com.example.demo.repositories.RestaurantRepository;
@Component
public class ProductServices 
{
	@Autowired
	private ProductRepository productRepository;
	@Autowired
	private RestaurantRepository restaurantRepository;

	public Restaurant getRestaurant(long id) {
		return restaurantRepository.findById(id).orElse(null);
	}

	public void addProduct(Product p)
	{
		this.productRepository.save(p);
	}

	public List<Product> getAllProducts()
	{
		List<Product> products=(List<Product>)this.productRepository.findAll();
		return products;
	}

	public Product getProduct(int id)
	{
		Optional<Product> optional = this.productRepository.findById(id);
		Product product=optional.get();
		return product;
	}

	public void updateproduct(Product p,int id)
	{
		p.setPid(id);
		Optional<Product> optional = this.productRepository.findById(id);
		Product prod=optional.get();

		if(prod.getPid()==id)
		{
			if (p.getRestaurant() == null) {
				p.setRestaurant(prod.getRestaurant());
			}
			this.productRepository.save(p);				
		}
	}
	public void deleteProduct(int id)
	{
		this.productRepository.deleteById(id);
	}

	public Product getProductByName(String name)
	{
		List<Product> products = this.productRepository.findByPnameContainingIgnoreCase(name);
		if(!products.isEmpty())
		{
			return products.get(0);
		}
		return null;
	}
}