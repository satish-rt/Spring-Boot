package com.example.demo.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entities.Driver;
import com.example.demo.entities.OrderStatus;
import com.example.demo.entities.Orders;
import com.example.demo.entities.User;
import com.example.demo.entities.Restaurant;
import com.example.demo.repositories.OrderRepository;
import com.example.demo.repositories.DriverRepository;
@Component
public class OrderServices
{
	@Autowired
	private OrderRepository orderRepository;
	@Autowired
	private DriverRepository driverRepository;
	public List<Orders> getOrders()
	{
		List<Orders> list=this.orderRepository.findAll();
		return list;
	}
	public Orders saveOrder(Orders order)
	{
		return this.orderRepository.save(order);
	}

	public void updateOrder(int id,Orders order)
	{
		order.setoId(id);
		this.orderRepository.save(order);
		 
	}

	public void deleteOrder(int id)
	{
		this.orderRepository.deleteById(id);
	}

	public List<Orders> getOrdersForUser(User user)
	{
	 return  this.orderRepository.findOrdersByUser(user);
	}

	public List<Orders> getOrdersForRestaurant(Restaurant restaurant) {
		return orderRepository.findByRestaurantOrderByOrderDateDesc(restaurant);
	}

	public List<Orders> getOrdersForDriver(Driver driver) {
		return orderRepository.findByDriverOrderByOrderDateDesc(driver);
	}

	public Orders getOrder(int id) {
		return orderRepository.findById(id).orElse(null);
	}

	public boolean belongsToUser(int orderId, User user) {
		Orders order = getOrder(orderId);
		return order != null && order.getUser() != null
				&& order.getUser().getU_id() == user.getU_id();
	}

	public List<Orders> getUnassignedOrders() {
		return orderRepository.findByDriverIsNullAndStatusOrderByOrderDateDesc(OrderStatus.PREPARING);
	}

	@Transactional
	public Driver claimOrder(int orderId, Driver currentDriver) {
		Orders order = orderRepository.findByIdForUpdate(orderId)
				.orElseThrow(() -> new IllegalStateException("Order is no longer available."));
		Driver driver = driverRepository.findByIdForUpdate(currentDriver.getId())
				.orElseThrow(() -> new IllegalStateException("Delivery partner account not found."));
		if (order.getDriver() != null || order.getStatus() != OrderStatus.PREPARING
				|| driver.getStatus() != Driver.Status.AVAILABLE) {
			throw new IllegalStateException("This order is no longer available for assignment.");
		}
		order.setDriver(driver);
		driver.setStatus(Driver.Status.ASSIGNED);
		orderRepository.save(order);
		return driverRepository.save(driver);
	}
	
}