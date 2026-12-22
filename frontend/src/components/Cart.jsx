
import { useState } from "react";
import {
  ArrowLeft,
  ShoppingCart,
  Plus,
  Minus,
  Trash2,
  MapPin,
  PackageCheck
} from "lucide-react";

import "../styles/Cart.css";

const ORDER_API = "http://localhost:8080/api/orders";

const DEFAULT_PRODUCT_IMAGE =
  "https://images.unsplash.com/photo-1542838132-92c53300491e?w=300";

const getCustomerDetails = () => {
  try {
    const storedCustomer =
      localStorage.getItem("customer") ||
      sessionStorage.getItem("customer");

    return storedCustomer ? JSON.parse(storedCustomer) : {};
  } catch {
    return {};
  }
};

const formatCurrency = (amount) =>
  Number(amount).toLocaleString("en-IN", {
    maximumFractionDigits: 2
  });

const getResponseData = async (response) => {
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

function Cart({ cart = [], setCart, onBack }) {
  const [customer] = useState(getCustomerDetails);

  const [deliveryAddress, setDeliveryAddress] = useState(
    customer.deliveryLocation || ""
  );

  const [placingOrder, setPlacingOrder] = useState(false);

  const totalAmount = cart.reduce((total, item) => {
    const price = Number(item.price);
    const quantity = Number(item.quantity);

    return total + price * quantity;
  }, 0);

  const totalQuantity = cart.reduce(
    (total, item) => total + Number(item.quantity || 0),
    0
  );

  const updateQuantity = (productId, change) => {
    setCart((previousCart) =>
      previousCart.map((item) => {
        if (item.id !== productId) {
          return item;
        }

        const currentQuantity = Number(item.quantity);
        const availableStock = Number(item.availableQuantity);
        const newQuantity = currentQuantity + change;

        if (!Number.isFinite(newQuantity) || newQuantity < 1) {
          return item;
        }

        if (
          !Number.isFinite(availableStock) ||
          newQuantity > availableStock
        ) {
          alert("You cannot order more than the available stock.");
          return item;
        }

        return {
          ...item,
          quantity: newQuantity
        };
      })
    );
  };

  const removeItem = (productId) => {
    setCart((previousCart) =>
      previousCart.filter((item) => item.id !== productId)
    );
  };

  const validateOrder = () => {
    if (!customer.id) {
      return "Please log in again.";
    }

    if (cart.length === 0) {
      return "Your cart is empty.";
    }

    if (!deliveryAddress.trim()) {
      return "Please enter your delivery address.";
    }

    const hasInvalidItem = cart.some((item) => {
      const quantity = Number(item.quantity);
      const price = Number(item.price);

      return (
        !item.id ||
        !Number.isFinite(quantity) ||
        quantity <= 0 ||
        !Number.isFinite(price) ||
        price <= 0
      );
    });

    if (hasInvalidItem) {
      return "Your cart contains invalid product details. Please check your cart.";
    }

    return "";
  };

  const placeOrder = async () => {
    const validationMessage = validateOrder();

    if (validationMessage) {
      alert(validationMessage);
      return;
    }

    try {
      setPlacingOrder(true);

      const orderData = {
        customer: {
          id: customer.id
        },
        deliveryAddress: deliveryAddress.trim(),
        items: cart.map((item) => ({
          product: {
            id: item.id
          },
          quantity: Number(item.quantity)
        }))
      };

      const response = await fetch(ORDER_API, {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        body: JSON.stringify(orderData)
      });

      const result = await getResponseData(response);

      if (!response.ok) {
        throw new Error(
          result.message || "Unable to place your order."
        );
      }

      alert("Order placed successfully!");

      setCart([]);
      onBack?.();
    } catch (error) {
      alert(
        error instanceof Error
          ? error.message
          : "Something went wrong while placing your order."
      );
    } finally {
      setPlacingOrder(false);
    }
  };

  return (
    <main className="cart-page">
      <header className="cart-header">
        <button
          type="button"
          className="cart-back-button"
          onClick={onBack}
          aria-label="Continue shopping"
        >
          <ArrowLeft size={19} />
          Continue Shopping
        </button>

        <h1>
          <ShoppingCart size={25} />
          My Cart
        </h1>
      </header>

      {cart.length === 0 ? (
        <section className="cart-empty">
          <ShoppingCart size={55} />

          <h2>Your cart is empty</h2>

          <p>
            Explore fresh products directly from farmers.
          </p>

          <button type="button" onClick={onBack}>
            Explore Products
          </button>
        </section>
      ) : (
        <div className="cart-layout">
          <section className="cart-items">
            <h2>Cart Items ({cart.length})</h2>

            {cart.map((item) => (
              <article className="cart-item" key={item.id}>
                <img
                  src={item.imageUrl || DEFAULT_PRODUCT_IMAGE}
                  alt={item.name || "Product"}
                  onError={(event) => {
                    event.currentTarget.onerror = null;
                    event.currentTarget.src = DEFAULT_PRODUCT_IMAGE;
                  }}
                />

                <div className="cart-item-details">
                  <h3>{item.name}</h3>

                  <p>
                    ₹{formatCurrency(item.price)}
                    {" / "}
                    {item.unit}
                  </p>

                  <div className="cart-quantity">
                    <button
                      type="button"
                      onClick={() => updateQuantity(item.id, -1)}
                      disabled={placingOrder || Number(item.quantity) <= 1}
                      aria-label={`Decrease ${item.name} quantity`}
                    >
                      <Minus size={15} />
                    </button>

                    <span>
                      {item.quantity} {item.unit}
                    </span>

                    <button
                      type="button"
                      onClick={() => updateQuantity(item.id, 1)}
                      disabled={placingOrder}
                      aria-label={`Increase ${item.name} quantity`}
                    >
                      <Plus size={15} />
                    </button>
                  </div>
                </div>

                <div className="cart-item-right">
                  <strong>
                    ₹
                    {formatCurrency(
                      Number(item.price) * Number(item.quantity)
                    )}
                  </strong>

                  <button
                    type="button"
                    className="cart-remove-button"
                    onClick={() => removeItem(item.id)}
                    disabled={placingOrder}
                    aria-label={`Remove ${item.name}`}
                  >
                    <Trash2 size={18} />
                  </button>
                </div>
              </article>
            ))}
          </section>

          <aside className="cart-summary">
            <h2>Order Summary</h2>

            <div className="cart-summary-row">
              <span>Total Items</span>
              <strong>{totalQuantity}</strong>
            </div>

            <div className="cart-summary-row">
              <span>Products</span>
              <strong>{cart.length}</strong>
            </div>

            <div className="cart-summary-row">
              <span>Delivery</span>
              <strong>Farmer Delivery</strong>
            </div>

            <div className="cart-total">
              <span>Total Amount</span>

              <strong>
                ₹{formatCurrency(totalAmount)}
              </strong>
            </div>

            <label htmlFor="delivery-address">
              <MapPin size={17} />
              Delivery Address
            </label>

            <textarea
              id="delivery-address"
              value={deliveryAddress}
              onChange={(event) =>
                setDeliveryAddress(event.target.value)
              }
              placeholder="Enter your complete delivery address"
              rows={3}
              maxLength={500}
              disabled={placingOrder}
            />

            <button
              type="button"
              className="place-order-button"
              onClick={placeOrder}
              disabled={placingOrder || cart.length === 0}
            >
              <PackageCheck size={19} />

              {placingOrder
                ? "Placing Order..."
                : "Place Order"}
            </button>
          </aside>
        </div>
      )}
    </main>
  );
}

export default Cart;
