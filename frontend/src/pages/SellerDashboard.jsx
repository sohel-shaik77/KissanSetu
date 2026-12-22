
import { useCallback, useEffect, useState } from "react";
import {
  Leaf,
  LayoutDashboard,
  PackagePlus,
  Package,
  ClipboardList,
  UserRound,
  LogOut,
  ShoppingCart,
  IndianRupee,
  Trash2,
  ArrowRight,
} from "lucide-react";

import "../styles/SellerDashboard.css";
import { getUser, logout } from "../session";
import FarmerOrders from "../components/FarmerOrders";

const API_URL = "http://localhost:8080/api/products";

const initialForm = {
  name: "",
  category: "Vegetables",
  price: "",
  unit: "kg",
  imageUrl: "",
  farmerName: "",
  location: "",
  availableQuantity: "",
};

const getErrorMessage = (error, fallbackMessage) => {
  if (error instanceof Error && error.message) {
    return error.message;
  }

  return fallbackMessage;
};

const readResponse = async (response) => {
  const responseText = await response.text();

  if (!responseText) {
    return {};
  }

  try {
    return JSON.parse(responseText);
  } catch {
    return { message: responseText };
  }
};

const formatCurrency = (amount) =>
  Number(amount).toLocaleString("en-IN", {
    maximumFractionDigits: 2,
  });

function SellerDashboard() {
  const [seller] = useState(() => getUser("seller"));
  const blankForm = { ...initialForm, farmerName: seller.fullName, location: seller.farmLocation || "" };
  const [allProducts, setProducts] = useState([]);
  const products = allProducts.filter(
    (product) => product.farmerName?.toLowerCase() === seller.fullName.toLowerCase()
  );
  const [editing, setEditing] = useState(null);
  const [orders, setOrders] = useState([]);
  const earnings = orders
    .filter((order) => order.status === "ACCEPTED")
    .reduce((total, order) => total + order.price * order.quantity, 0);

  const sellerName = seller.fullName;
  const loadOrders = useCallback(() => {
    fetch(`http://localhost:8080/api/orders/farmer/${encodeURIComponent(sellerName)}`)
      .then((response) => (response.ok ? response.json() : []))
      .then(setOrders)
      .catch(() => setOrders([]));
  }, [sellerName]);

  useEffect(loadOrders, [loadOrders]);
  const [formData, setFormData] = useState(() => ({ ...blankForm }));
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(false);
  const [deletingProductId, setDeletingProductId] = useState(null);

  // Image upload states
  const [selectedImage, setSelectedImage] = useState(null);
  const [imagePreview, setImagePreview] = useState("");

  const fetchProducts = useCallback(async () => {
    const response = await fetch(API_URL);

    if (!response.ok) {
      throw new Error("Unable to load products. Please try again.");
    }

    const data = await readResponse(response);

    if (!Array.isArray(data)) {
      throw new TypeError("The server returned an invalid product list.");
    }

    return data;
  }, []);

  useEffect(() => {
    let cancelled = false;

    fetchProducts()
      .then((data) => {
        if (!cancelled) {
          setProducts(data);
        }
      })
      .catch((error) => {
        if (!cancelled) {
          setMessage(
            getErrorMessage(error, "Unable to load products.")
          );
        }
      });

    return () => {
      cancelled = true;
    };
  }, [fetchProducts]);

  // Clean up image preview URL.
  useEffect(() => {
    return () => {
      if (imagePreview) {
        URL.revokeObjectURL(imagePreview);
      }
    };
  }, [imagePreview]);

  const handleChange = (event) => {
    const { name, value } = event.target;

    setFormData((previous) => ({
      ...previous,
      [name]: value,
    }));
  };

  // Select image from gallery or computer.
  const handleImageChange = (event) => {
    const file = event.target.files?.[0];

    if (!file) {
      return;
    }

    const allowedTypes = [
      "image/jpeg",
      "image/png",
      "image/webp",
    ];

    if (!allowedTypes.includes(file.type)) {
      setMessage("Please select a JPG, PNG, or WEBP image.");
      event.target.value = "";
      return;
    }

    if (file.size > 5 * 1024 * 1024) {
      setMessage("Image size must be less than 5 MB.");
      event.target.value = "";
      return;
    }

    setMessage("");
    setSelectedImage(file);
    setImagePreview(URL.createObjectURL(file));
  };

  // Remove selected image.
  const handleRemoveImage = () => {
    setSelectedImage(null);
    setImagePreview("");

    const fileInput = document.getElementById("product-image");

    if (fileInput) {
      fileInput.value = "";
    }
  };

  // Upload image to backend.
  const uploadSelectedImage = async () => {
    if (!selectedImage) {
      return "";
    }

    const imageFormData = new FormData();
    imageFormData.append("file", selectedImage);

    const response = await fetch(`${API_URL}/upload-image`, {
      method: "POST",
      body: imageFormData,
    });

    const result = await readResponse(response);

    if (!response.ok) {
      throw new Error(
        result.message || "Unable to upload image."
      );
    }

    if (!result.imageUrl) {
      throw new Error(
        "Image uploaded, but the server did not return an image URL."
      );
    }

    return result.imageUrl;
  };

  const validateForm = () => {
    const price = Number(formData.price);
    const quantity = Number(formData.availableQuantity);

    if (
      !formData.name.trim() ||
      !formData.farmerName.trim() ||
      !formData.location.trim()
    ) {
      return "Please fill in all required product details.";
    }

    if (!Number.isFinite(price) || price <= 0) {
      return "Please enter a valid product price.";
    }

    if (!Number.isFinite(quantity) || quantity <= 0) {
      return "Please enter a valid available quantity.";
    }

    return "";
  };

  // Add product with uploaded image URL.
  const handleSubmit = async (event) => {
    event.preventDefault();

    if (loading) {
      return;
    }

    setMessage("");

    const validationMessage = validateForm();

    if (validationMessage) {
      setMessage(validationMessage);
      return;
    }

    setLoading(true);

    try {
      // Step 1: Upload image.
      const uploadedImageUrl = await uploadSelectedImage();

      // Step 2: Prepare product details.
      const productData = {
        ...formData,
        name: formData.name.trim(),
        farmerName: formData.farmerName.trim(),
        location: formData.location.trim(),
        imageUrl: uploadedImageUrl || editing?.imageUrl || "",
        price: Number(formData.price),
        availableQuantity: Number(formData.availableQuantity),
      };

      // Step 3: Save product.
      const response = await fetch(editing ? `${API_URL}/${editing.id}` : API_URL, {
        method: editing ? "PUT" : "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(productData),
      });

      const result = await readResponse(response);

      if (!response.ok) {
        throw new Error(
          result.message || "Unable to add product. Please try again."
        );
      }

      // Step 4: Reset form.
      setFormData({ ...blankForm });
      setEditing(null);
      handleRemoveImage();

      setMessage(editing ? "Product updated successfully!" : "Product added successfully!");

      // Step 5: Refresh product list.
      const updatedProducts = await fetchProducts();
      setProducts(updatedProducts);
    } catch (error) {
      setMessage(
        getErrorMessage(error, "Unable to add product.")
      );
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (productId) => {
    if (deletingProductId !== null) {
      return;
    }

    const confirmed = window.confirm(
      "Are you sure you want to delete this product?"
    );

    if (!confirmed) {
      return;
    }

    setMessage("");
    setDeletingProductId(productId);

    try {
      const response = await fetch(`${API_URL}/${productId}`, {
        method: "DELETE",
      });

      // The database keeps ordered products, so mark those as sold instead
      if (response.status === 500) {
        const sold = await fetch(`${API_URL}/${productId}/sold`, { method: "PATCH" });
        if (sold.ok) {
          setProducts(await fetchProducts());
          setMessage("This product has orders, so it was marked as sold.");
          return;
        }
      }

      if (!response.ok) {
        const result = await readResponse(response);

        throw new Error(
          result.message || "Unable to delete product."
        );
      }

      setProducts((previousProducts) =>
        previousProducts.filter(
          (product) => product.id !== productId
        )
      );

      setMessage("Product deleted successfully!");
    } catch (error) {
      setMessage(
        getErrorMessage(error, "Unable to delete product.")
      );
    } finally {
      setDeletingProductId(null);
    }
  };

  const handleLogout = () => {
    logout("seller");
  };

  return (
    <div className="seller-dashboard">
      <aside className="seller-sidebar">
        <div className="seller-brand">
          <div className="brand-logo">
            <Leaf size={32} />
          </div>

          <h2>Kissan Setu</h2>
        </div>

        <nav className="seller-nav">
          <a href="#dashboard" className="seller-nav-link active">
            <LayoutDashboard size={20} />
            Dashboard
          </a>

          <a href="#add-product" className="seller-nav-link">
            <PackagePlus size={20} />
            Add Product
          </a>

          <a href="#products" className="seller-nav-link">
            <Package size={20} />
            My Products
          </a>

          <a href="#farmer-orders" className="seller-nav-link">
            <ClipboardList size={20} />
            Orders
          </a>

          <a href="#profile" className="seller-nav-link">
            <UserRound size={20} />
            Profile
          </a>
        </nav>

        <div className="seller-sidebar-bottom">
          <a
            href="/"
            className="seller-nav-link"
            onClick={handleLogout}
          >
            <LogOut size={20} />
            Logout
          </a>
        </div>
      </aside>

      <main className="seller-main" id="dashboard">
        <header className="seller-topbar">
          <div className="seller-page-title">
            <Leaf size={29} />
            <h2>Farmer Dashboard</h2>
          </div>

          <div className="seller-top-actions">

            <button
              className="seller-account-button"
              type="button"
              aria-label="Farmer panel"
            >
              <span>{seller.fullName}</span>
            </button>
          </div>
        </header>

        <section className="seller-stats">
          <div className="seller-stat-card products-card">
            <div className="stat-icon">
              <Leaf size={28} />
            </div>

            <div>
              <p>My Products</p>
              <h2>{products.length}</h2>
            </div>
          </div>

          <div className="seller-stat-card orders-card">
            <div className="stat-icon">
              <ShoppingCart size={28} />
            </div>

            <div>
              <p>Total Orders</p>
              <h2>{new Set(orders.map((order) => order.orderId)).size}</h2>
            </div>
          </div>

          <div className="seller-stat-card earnings-card">
            <div className="stat-icon">
              <IndianRupee size={28} />
            </div>

            <div>
              <p>Total Earnings</p>
              <h2>₹{formatCurrency(earnings)}</h2>
            </div>
          </div>
        </section>

        {message && (
          <output className="product-message" aria-live="polite">
            {message}
          </output>
        )}

        <section className="seller-growth-banner">
          <div className="growth-icon">
            <Leaf size={48} />
          </div>

          <div className="growth-copy">
            <h2>Grow Together with Kissan Setu</h2>
            <p>
              Reach more buyers and get the best price for your produce.
            </p>
          </div>

          <a href="#add-product" className="growth-action">
            Add Product
            <ArrowRight size={20} />
          </a>
        </section>

        {/* Add Product Section */}
        <section
          className="seller-panel add-product-panel"
          id="add-product"
        >
          <h2 id="profile">{editing ? "Edit Product" : "Add New Product"}</h2>
          <p>{seller.fullName} · {seller.farmName} · {seller.farmLocation} · {seller.email}</p>

          <form className="product-form" onSubmit={handleSubmit}>
            <label>
              <span>Product Name</span>
              <input
                name="name"
                value={formData.name}
                onChange={handleChange}
                placeholder="Example: Tomatoes"
                maxLength={100}
                required
                disabled={loading}
              />
            </label>

            <label>
              <span>Category</span>
              <select
                name="category"
                value={formData.category}
                onChange={handleChange}
                disabled={loading}
              >
                <option>Vegetables</option>
                <option>Fruits</option>
                <option>Grains</option>
                <option>Pulses</option>
                <option>Other</option>
              </select>
            </label>

            <label>
              <span>Price (₹)</span>
              <input
                type="number"
                name="price"
                min="0.01"
                step="0.01"
                value={formData.price}
                onChange={handleChange}
                placeholder="Enter price"
                required
                disabled={loading}
              />
            </label>

            <label>
              <span>Unit</span>
              <select
                name="unit"
                value={formData.unit}
                onChange={handleChange}
                disabled={loading}
              >
                <option value="kg">kg</option>
                <option value="quintal">quintal</option>
                <option value="piece">piece</option>
                <option value="bag">bag</option>
              </select>
            </label>

            <label>
              <span>Available Quantity</span>
              <input
                type="number"
                name="availableQuantity"
                min="0.01"
                step="0.01"
                value={formData.availableQuantity}
                onChange={handleChange}
                placeholder="Enter quantity"
                required
                disabled={loading}
              />
            </label>

            <label>
              <span>Farmer Name</span>
              <input
                name="farmerName"
                value={formData.farmerName}
                readOnly
                placeholder="Enter farmer name"
                maxLength={100}
                required
                disabled={loading}
              />
            </label>

            <label>
              <span>Location</span>
              <input
                name="location"
                value={formData.location}
                onChange={handleChange}
                placeholder="Example: Nalgonda"
                maxLength={200}
                required
                disabled={loading}
              />
            </label>

            {/* Image Upload */}
            <label>
              <span>Product Image (Optional)</span>

              <input
                id="product-image"
                type="file"
                accept="image/jpeg,image/png,image/webp"
                onChange={handleImageChange}
                disabled={loading}
              />
            </label>

            {/* Image Preview */}
            {imagePreview && (
              <div className="image-preview-container">
                <p>Image Preview:</p>

                <img
                  src={imagePreview}
                  alt="Selected product"
                  className="image-preview"
                />

                <button
                  type="button"
                  className="remove-image-button"
                  onClick={handleRemoveImage}
                  disabled={loading}
                >
                  Remove Image
                </button>
              </div>
            )}

            <button type="submit" disabled={loading}>
              {loading ? "Saving..." : editing ? "Save Changes" : "Add Product"}
            </button>
            {editing && (
              <button type="button" onClick={() => { setEditing(null); setFormData({ ...blankForm }); }}>
                Cancel
              </button>
            )}
          </form>
        </section>

        {/* My Products Section */}
        <section
          className="seller-panel my-products-panel"
          id="products"
        >
          <h2>My Products</h2>

          {products.length === 0 ? (
            <p>No products available yet.</p>
          ) : (
            <div className="product-list">
              {products.map((product) => (
                <article className="product-row" key={product.id}>
                  {product.imageUrl && (
                    <img
                      src={product.imageUrl}
                      alt={product.name}
                    />
                  )}

                  <div>
                    <h3>{product.name}</h3>

                    <p>
                      {product.category} · ₹
                      {formatCurrency(product.price)}/{product.unit}
                    </p>

                    <p>
                      Quantity: {product.availableQuantity} ·{" "}
                      {product.location}
                    </p>

                    <p>Farmer: {product.farmerName}</p>

                    <span>
                      {product.sold ? "Sold" : "Available"}
                    </span>
                  </div>

                  <button
                    type="button"
                    aria-label={`Edit ${product.name}`}
                    onClick={() => {
                      setEditing(product);
                      setFormData({ ...product, availableQuantity: product.availableQuantity || "" });
                      document.getElementById("add-product").scrollIntoView();
                    }}
                  >
                    Edit
                  </button>
                  <button
                    type="button"
                    className="delete-product-button"
                    onClick={() => handleDelete(product.id)}
                    disabled={deletingProductId !== null}
                    aria-label={`Delete ${product.name}`}
                  >
                    <Trash2 size={18} />

                    {deletingProductId === product.id
                      ? "Deleting..."
                      : "Delete"}
                  </button>
                </article>
              ))}
            </div>
          )}
        </section>

        <div id="farmer-orders">
          <FarmerOrders sellerName={seller.fullName} onChange={loadOrders} />
        </div>
      </main>
    </div>
  );
}

export default SellerDashboard;
