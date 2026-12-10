import { useState, useEffect, useCallback } from 'react';

/**
 * Reusable hook driving server-side indexed Pagination, Search, and Filtering for ErpDataGrid.
 */
export const useServerGrid = (fetcher, initialFilters = {}, initialSize = 10) => {
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(initialSize);
  const [search, setSearch] = useState('');
  const [filters, setFilters] = useState(initialFilters);
  const [rows, setRows] = useState([]);
  const [totalElements, setTotalElements] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [loading, setLoading] = useState(false);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const cleanFilters = {};
      Object.entries(filters).forEach(([k, v]) => {
        if (v !== '' && v !== null && v !== undefined) {
          cleanFilters[k] = v;
        }
      });
      const res = await fetcher({
        page,
        size,
        search: search.trim() || undefined,
        ...cleanFilters
      });
      setRows(res?.content || []);
      setTotalElements(res?.totalElements ?? 0);
      setTotalPages(res?.totalPages ?? 1);
    } catch {
      // Handled gracefully by caller alerts if needed
    } finally {
      setLoading(false);
    }
  }, [fetcher, page, size, search, filters]);

  useEffect(() => {
    load();
  }, [load]);

  const handleSearchChange = useCallback((val) => {
    setSearch((prev) => {
      if (prev !== val) setPage(0);
      return val;
    });
  }, []);

  const setFilter = useCallback((key, val) => {
    setFilters((prev) => ({ ...prev, [key]: val }));
    setPage(0);
  }, []);

  const handleSizeChange = useCallback((newSize) => {
    setSize(newSize);
    setPage(0);
  }, []);

  return {
    rows,
    page,
    size,
    search,
    filters,
    totalElements,
    totalPages,
    loading,
    setPage,
    setSize: handleSizeChange,
    setSearch: handleSearchChange,
    setFilter,
    refresh: load
  };
};

