package com.uca.dao;

import com.uca.exceptions.ServiceException;

import java.sql.Connection;
import java.util.ArrayList;

public abstract class GenericDAO<T> {

    protected Connection connect = Connector.getInstance();

    public abstract ArrayList<T> getAll() throws ServiceException;

    public abstract T getById(int id) throws ServiceException;

    public abstract void update(int id, T obj) throws ServiceException;

    public abstract T create(T obj) throws ServiceException;

    public abstract void delete(int id) throws ServiceException;
}
