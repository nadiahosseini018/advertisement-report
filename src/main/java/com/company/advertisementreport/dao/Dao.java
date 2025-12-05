package com.company.advertisementreport.dao;

import java.util.List;
import java.util.Optional;

public interface Dao<E, ID> {
	public void save(E e);

	public Optional<E> findById(ID id);

	public List<E> findAll();

	public boolean update(E click);

	public boolean delete(ID id);

	public long count();

}
