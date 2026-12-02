/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author lolit
 */
public class Producto 
{
 private int id;
 private String nombre;
 private String categoria;
 private double precio;
 private int stock;
 
 public Producto() {}
 
 public Producto(int id, String nombre, double precio,String categoria ,int stock)
 {
  this.id= id;
  this.nombre= nombre;
  this.categoria= categoria;
  this.precio= precio;
  this.stock= stock;
 }
 
 public int getId() {return id;}
 public void setId(int id) {this.id= id;}
 
 public String getNombre() {return nombre;}
 public void setNombre(String nombre){this.nombre= nombre;}
 
 public String getCategoria() {return categoria;}
 public void setCategoria(String categoria) {this.categoria= categoria;}
 
 public double getPrecio() {return precio;}
 public void setPrecio(double precio) {this.precio= precio;}
 
 public int getStock() {return stock;}
 public void setStock(int stock) {this.stock= stock;}
 
 public boolean tieneStock()
 {return this.stock > 0;}
}
