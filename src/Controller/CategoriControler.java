/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Model.categories;
import Model.interfaces.categoriesInterface;
import java.sql.SQLException;
/**
 *
 * @author vallen
 */
public class CategoriControler {
    private categories cat = new categories();
    
    public void addCategories (categoriesInterface categories) throws SQLException{
        categories.dihapus = false;
        cat.add(categories);
    }
}
