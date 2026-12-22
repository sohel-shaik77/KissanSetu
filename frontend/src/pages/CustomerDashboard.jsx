import { useCallback, useEffect, useMemo, useState } from "react";
import {
  Leaf,
  Search,
  ShoppingCart,
  UserRound,
  Heart,
  MapPin,
  Store,
  Plus,
  Minus,
  Package,
  RefreshCw,
  LogOut,
} from "lucide-react";

import { logout } from "../session";
import Cart from "../components/Cart";
import "../styles/CustomerDashboard.css";

const API_URL = "http://localhost:8080/api/products";

const FALLBACK_IMAGE =
  "https://images.unsplash.com/photo-1540420773420-3366772f4999?w=800";

const getCustomer = () => {
  try {
    const stored =
      localStorage.getItem("customer") || sessionStorage.getItem("customer");
    return (stored && JSON.parse(stored)) || {};
  } catch {
    return {};
  }
};

const getCartKey = (customerId) => `cart_${customerId ?? "guest"}`;

const loadCart = (customerId) => {
  try {
    const saved = JSON.parse(localStorage.getItem(getCartKey(customerId)));
    return Array.isArray(saved) ? saved : [];
  } catch {
    return [];
  }
};

// Whole units that can be ordered (order quantities are whole numbers)
const getStock = (product) =>
  product.sold ? 0 : Math.floor(Number(product.availableQuantity) || 0);

// Match saved cart items with the latest price and stock
const syncCart = (items, products) =>
  products === null
    ? items
    : items.flatMap((item) => {
        const latest = products.find((product) => product.id === item.id);
        const stock = latest ? getStock(latest) : 0;

        return stock > 0
          ? [{ ...latest, quantity: Math.min(item.quantity, stock) }]
          : [];
      });

const fetchProductList = async () => {
  const response = await fetch(API_URL);

  if (!response.ok) {
    throw new Error("Unable to load products.");
  }

  const data = await response.json();
  return Array.isArray(data) ? data : [];
};

function CustomerDashboard() {
  const [customer] = useState(getCustomer);
  // null until the first successful load
  const [productList, setProductList] = useState(null);
  const products = useMemo(() => productList ?? [], [productList]);
  const [search, setSearch] = useState("");
  const [selectedCategory, setSelectedCategory] = useState("All");
  const [favourites, setFavourites] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem(`fav_${customer.id}`)) || [];
    } catch {
      return [];
    }
  });
  const [onlyFavourites, setOnlyFavourites] = useState(false);
  const [showAccount, setShowAccount] = useState(false);
  const [sort, setSort] = useState("");

  useEffect(() => {
    localStorage.setItem(`fav_${customer.id}`, JSON.stringify(favourites));
  }, [favourites, customer.id]);

  const [savedCart, setSavedCart] = useState(() => loadCart(customer.id));
  const [showCart, setShowCart] = useState(false);
  const [quantities, setQuantities] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  // FETCH PRODUCTS FROM BACKEND
  const loadProducts = useCallback(
    () =>
      fetchProductList()
        .then((data) => {
          setProductList(data);
          setError("");
        })
        .catch((err) => {
          console.error("Product loading error:", err);
          setError("Unable to load products. Please try again.");
        })
        .finally(() => setLoading(false)),
    []
  );

  useEffect(() => {
    void loadProducts();
  }, [loadProducts]);

  const retryLoading = () => {
    setLoading(true);
    setError("");
    void loadProducts();
  };

  // CART (kept after page refresh)
  const cart = useMemo(
    () => syncCart(savedCart, productList),
    [savedCart, productList]
  );

  useEffect(() => {
    try {
      localStorage.setItem(getCartKey(customer.id), JSON.stringify(savedCart));
    } catch {
      // Storage unavailable: the cart still works until the page is closed
    }
  }, [savedCart, customer.id]);

  const setCart = (update) => {
    setSavedCart((previous) => {
      const current = syncCart(previous, productList);
      return typeof update === "function" ? update(current) : update;
    });
  };

  // PRODUCT CATEGORIES
  const categories = useMemo(() => {
    const values = products
      .map((product) => product.category)
      .filter(Boolean);

    return ["All", ...new Set(values)];
  }, [products]);

  // SEARCH AND CATEGORY FILTER
  const filteredProducts = useMemo(() => {
    return products
      .filter((product) => {
        const searchText = search.toLowerCase();

        const matchesSearch =
          (product.name || "").toLowerCase().includes(searchText) ||
          (product.category || "").toLowerCase().includes(searchText) ||
          (product.location || product.farmLocation || "")
            .toLowerCase()
            .includes(searchText) ||
          (product.farmerName || product.sellerName || "")
            .toLowerCase()
            .includes(searchText);

        const matchesCategory =
          selectedCategory === "All" ||
          product.category === selectedCategory;

        const isAvailable = !product.sold;
        return (
          matchesSearch &&
          matchesCategory &&
          isAvailable &&
          (!onlyFavourites || favourites.includes(product.id))
        );
      })
      .sort((a, b) => {
        if (sort === "low") return a.price - b.price;
        if (sort === "high") return b.price - a.price;
        if (sort === "name") return a.name.localeCompare(b.name);
        return 0;
      });
  }, [products, search, selectedCategory, onlyFavourites, favourites, sort]);

  // FAVOURITES
  const toggleFavourite = (productId) => {
    setFavourites((previous) =>
      previous.includes(productId)
        ? previous.filter((id) => id !== productId)
        : [...previous, productId]
    );
  };

  // QUANTITY
  const getQuantity = (productId) => {
    return quantities[productId] || 1;
  };

  const updateQuantity = (productId, value) => {
    const quantity = Math.max(1, Math.floor(Number(value)) || 1);

    setQuantities((previous) => ({
      ...previous,
      [productId]: quantity,
    }));
  };

  // ADD TO CART
  const addToCart = (product) => {
    const quantity = getQuantity(product.id);

    if (quantity > getStock(product)) {
      return;
    }

    setCart((previous) => [
      ...previous.filter((item) => item.id !== product.id),
      { ...product, quantity },
    ]);
  };

  // CHANGE CART QUANTITY
  const changeCartQuantity = (productId, amount) => {
    setCart((previous) =>
      previous.flatMap((item) => {
        if (item.id !== productId) {
          return [item];
        }

        const quantity = Math.min(item.quantity + amount, getStock(item));
        return quantity > 0 ? [{ ...item, quantity }] : [];
      })
    );
  };

  // CART TOTAL ITEMS
  const cartCount = cart.reduce((total, item) => total + item.quantity, 0);

  const closeCart = () => {
    setShowCart(false);
    void loadProducts(); // show the stock left after an order
  };

  // SCROLL TO PRODUCTS
  const scrollToProducts = () => {
    document.getElementById("customer-products")?.scrollIntoView({
      behavior: "smooth",
    });
  };

  if (showCart) {
    return <Cart cart={cart} setCart={setCart} onBack={closeCart} />;
  }

  // RENDER DASHBOARD
  return (
    <div className="customer-dashboard">
      {/* HEADER */}
      <header className="customer-header">
        <div className="customer-brand">
          <Leaf size={35} color="#087541" />
          <h2>Kissan Setu</h2>
        </div>

        <div className="customer-search">
          <Search size={19} />

          <input
            type="text"
            placeholder="Search crops, vegetables, fruits..."
            value={search}
            onChange={(event) => setSearch(event.target.value)}
          />
        </div>

        <div className="customer-header-actions">
          <button
            className="customer-header-icon"
            type="button"
            title="Favourites"
            onClick={() => {
              setSearch("");
              setSelectedCategory("All");
              setOnlyFavourites((previous) => !previous);
              scrollToProducts();
            }}
          >
            <Heart size={19} />
            <span>Favourites ({favourites.length})</span>
          </button>

          <button
            className="customer-cart"
            type="button"
            title="Shopping cart"
            onClick={() => setShowCart(true)}
          >
            <ShoppingCart size={19} />
            <span>Cart ({cartCount})</span>
          </button>

          <button
            className="customer-account"
            type="button"
            title="Account"
            onClick={() => setShowAccount((previous) => !previous)}
          >
            <UserRound size={19} />
            <span>{customer.fullName || "Account"}</span>
          </button>

          {/* LOGOUT BUTTON */}
          <button
            className="customer-cart"
            type="button"
            title="Logout"
            onClick={() => logout("customer")}
          >
            <LogOut size={19} />
            <span>Logout</span>
          </button>
        </div>
      </header>

      {showAccount && (
        <section className="customer-location" aria-label="Account details">
          <span>
            {customer.fullName} · {customer.email} · {customer.deliveryLocation}
          </span>
        </section>
      )}

      {/* WELCOME BANNER */}
      <section className="customer-banner">
        <div className="customer-banner-content">
          <div className="customer-banner-tag">
            <Leaf size={16} />
            FARM FRESH PRODUCTS
          </div>

          <h1>Fresh From Farms, Direct To You</h1>

          <p>
            Buy fresh and quality products directly from farmers.
            Support farmers and enjoy fair prices without middlemen.
          </p>

          <button
            className="customer-shop-button"
            type="button"
            onClick={scrollToProducts}
          >
            Shop Now
          </button>
        </div>
      </section>

      {/* LOCATION */}
      <div className="customer-location">
        <MapPin size={18} />
        <span>
          {customer.fullName ? `Welcome, ${customer.fullName}! ` : ""}
          Explore fresh products from farmers near you
        </span>
      </div>

      {/* CATEGORIES */}
      <section className="customer-categories">
        <div className="customer-section-title">
          <div>
            <h2>Shop by Category</h2>
            <p>Choose your favourite farm products</p>
          </div>
        </div>

        <div className="category-list">
          {categories.map((category) => (
            <button
              key={category}
              type="button"
              className={`category-button ${
                selectedCategory === category ? "active" : ""
              }`}
              onClick={() => setSelectedCategory(category)}
            >
              {category}
            </button>
          ))}
        </div>
      </section>

      {/* PRODUCTS */}
      <section
        className="customer-products"
        id="customer-products"
      >
        <div className="customer-section-title">
          <div>
            <h2>Fresh Farm Products</h2>
            <p>Products directly available from farmers</p>
          </div>

          <span>{filteredProducts.length} Products</span>
          <select
            aria-label="Sort products"
            value={sort}
            onChange={(event) => setSort(event.target.value)}
          >
            <option value="">Sort: default</option>
            <option value="low">Price: low to high</option>
            <option value="high">Price: high to low</option>
            <option value="name">Name: A to Z</option>
          </select>
        </div>

        {/* LOADING */}
        {loading && (
          <div className="customer-no-products">
            <RefreshCw size={30} />
            <h3>Loading products...</h3>
          </div>
        )}

        {/* ERROR */}
        {!loading && error && (
          <div className="customer-no-products">
            <h3>{error}</h3>

            <button
              className="product-add-button"
              type="button"
              onClick={retryLoading}
            >
              Try Again
            </button>
          </div>
        )}

        {/* PRODUCT GRID */}
        {!loading && !error && (
          <div className="customer-product-grid">
            {filteredProducts.length === 0 ? (
              <div className="customer-no-products">
                <Package size={40} />
                <h3>No products found</h3>
                <p>Try searching for another product.</p>
              </div>
            ) : (
              filteredProducts.map((product) => {
                const productId = product.id;
                const cartItem = cart.find((item) => item.id === productId);
                const imageUrl = product.imageUrl || FALLBACK_IMAGE;
                const availableQuantity = getStock(product);

                return (
                  <article
                    className="customer-product-card"
                    key={productId}
                  >
                    {/* PRODUCT IMAGE */}
                    <div className="product-image">
                      <img
                        src={imageUrl}
                        alt={product.name || "Fresh farm product"}
                        onError={(event) => {
                          event.currentTarget.onerror = null;
                          event.currentTarget.src = FALLBACK_IMAGE;
                        }}
                      />

                      {cartItem && (
                        <span className="product-added-label">
                          Added to Cart
                        </span>
                      )}

                      <button
                        className="product-favourite"
                        type="button"
                        title="Add to favourites"
                        aria-label={`Toggle favourite for ${product.name}`}
                        onClick={() => toggleFavourite(productId)}
                      >
                        <Heart
                          size={19}
                          fill={
                            favourites.includes(productId)
                              ? "#c62828"
                              : "none"
                          }
                          color={
                            favourites.includes(productId)
                              ? "#c62828"
                              : "#405c47"
                          }
                        />
                      </button>
                    </div>

                    {/* PRODUCT INFORMATION */}
                    <div className="product-information">
                      <span className="product-category">
                        {product.category || "Farm Product"}
                      </span>

                      <h3>{product.name || "Unnamed Product"}</h3>

                      <div className="product-farmer">
                        <Store size={15} />
                        <span>
                          Farmer:{" "}
                          {product.farmerName ||
                            product.sellerName ||
                            "Local Farmer"}
                        </span>
                      </div>

                      <div className="product-location">
                        <MapPin size={15} />
                        <span>
                          {product.location ||
                            product.farmLocation ||
                            "Location unavailable"}
                        </span>
                      </div>

                      <div className="product-price">
                        <strong>
                          ₹{Number(product.price || 0).toLocaleString("en-IN")}
                        </strong>
                        <span> / {product.unit || "kg"}</span>
                      </div>

                      <div className="product-bottom">
                        <span>
                          Available:{" "}
                          {Number(product.availableQuantity || 0).toLocaleString(
                            "en-IN"
                          )}{" "}
                          {product.unit || "kg"}
                          {product.unit === "quintal" &&
                            ` (${product.availableQuantity * 100} kg)`}
                          {product.unit === "kg" &&
                            ` (${product.availableQuantity / 100} quintal)`}
                        </span>
                      </div>

                      {/* QUANTITY SELECTION */}
                      {!cartItem ? (
                        <>
                          <label
                            className="product-quantity-label"
                            htmlFor={`quantity-${productId}`}
                          >
                            Select Quantity
                          </label>

                          <div className="product-quantity-controls">
                            <input
                              id={`quantity-${productId}`}
                              className="product-quantity-select"
                              type="number"
                              min="1"
                              max={availableQuantity || undefined}
                              value={getQuantity(productId)}
                              onChange={(event) =>
                                updateQuantity(
                                  productId,
                                  event.target.value
                                )
                              }
                            />

                            <span className="product-unit-fixed">
                              {product.unit || "kg"}
                            </span>
                          </div>

                          <button
                            className="product-add-button"
                            type="button"
                            disabled={
                              !Number.isFinite(availableQuantity) ||
                              availableQuantity <= 0 ||
                              getQuantity(productId) > availableQuantity
                            }
                            onClick={() => addToCart(product)}
                          >
                            <ShoppingCart size={16} />
                            Add to Cart
                          </button>
                        </>
                      ) : (
                        <div className="product-cart-controls">
                          <button
                            className="product-quantity-button"
                            type="button"
                            aria-label="Decrease cart quantity"
                            onClick={() =>
                              changeCartQuantity(productId, -1)
                            }
                          >
                            <Minus size={16} />
                          </button>

                          <span>
                            {cartItem.quantity} {product.unit || "kg"}
                          </span>

                          <button
                            className="product-quantity-button"
                            type="button"
                            aria-label="Increase cart quantity"
                            disabled={
                              cartItem.quantity >= availableQuantity
                            }
                            onClick={() =>
                              changeCartQuantity(productId, 1)
                            }
                          >
                            <Plus size={16} />
                          </button>
                        </div>
                      )}

                      {cartItem && (
                        <p className="product-cart-status">
                          Added successfully to your cart.
                        </p>
                      )}
                    </div>
                  </article>
                );
              })
            )}
          </div>
        )}
      </section>

      {/* FOOTER */}
      <footer className="customer-footer">
        <Leaf size={17} />
        <span>
          © {new Date().getFullYear()} Kissan Setu. Connecting Farmers
          and Customers.
        </span>
      </footer>
    </div>
  );
}

export default CustomerDashboard;