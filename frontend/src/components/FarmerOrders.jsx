
import { useState } from "react";

const API_URL = "http://localhost:8080/api/orders";

async function getResponseData(response) {
  const responseText = await response.text();

  if (!responseText) {
    return {};
  }

  try {
    return JSON.parse(responseText);
  } catch {
    throw new TypeError("The server returned an invalid response.");
  }
}

function getErrorMessage(error, fallbackMessage) {
  return error instanceof Error
    ? error.message
    : fallbackMessage;
}

function FarmerOrders({ sellerName, onChange }) {
  const farmerName = sellerName;
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(false);
  const [updatingItemId, setUpdatingItemId] = useState(null);
  const [message, setMessage] = useState("");

  const fetchOrders = async () => {
    const trimmedFarmerName = farmerName.trim();

    if (!trimmedFarmerName) {
      setMessage("Please enter your farmer name.");
      return;
    }

    setLoading(true);
    setMessage("");

    try {
      const response = await fetch(
        `${API_URL}/farmer/${encodeURIComponent(trimmedFarmerName)}`
      );

      const data = await getResponseData(response);

      if (!response.ok) {
        throw new Error(
          data.message || "Unable to load orders."
        );
      }

      if (!Array.isArray(data)) {
        throw new TypeError("Invalid orders data received.");
      }

      setOrders(data);
      setMessage(
        data.length === 0 ? "No orders received yet." : ""
      );
    } catch (error) {
      setOrders([]);
      setMessage(
        getErrorMessage(error, "Unable to load orders.")
      );
    } finally {
      setLoading(false);
    }
  };

  const updateOrderStatus = async (itemId, status) => {
    if (!farmerName.trim() || updatingItemId !== null) {
      return;
    }

    setUpdatingItemId(itemId);
    setMessage("");

    try {
      const response = await fetch(
        `${API_URL}/farmer/item/${itemId}/status`,
        {
          method: "PUT",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify({
            farmerName: farmerName.trim(),
            status,
          }),
        }
      );

      const data = await getResponseData(response);

      if (!response.ok) {
        throw new Error(
          data.message || "Unable to update order."
        );
      }

      setMessage(data.message || "Order status updated.");

      await fetchOrders();
      onChange();
    } catch (error) {
      setMessage(
        getErrorMessage(error, "Unable to update order.")
      );
    } finally {
      setUpdatingItemId(null);
    }
  };

  return (
    <section className="seller-panel farmer-orders-panel">
      <h2>Farmer Order Management</h2>

      <div className="farmer-order-search">
        <input
          type="text"
          value={farmerName}
          readOnly
          placeholder="Enter your registered farmer name"
          aria-label="Registered farmer name"
          maxLength={100}
        />

        <button
          type="button"
          onClick={fetchOrders}
          disabled={loading || updatingItemId !== null}
        >
          {loading ? "Loading..." : "View Orders"}
        </button>
      </div>

      {message && (
        <output className="farmer-order-message">
          {message}
        </output>
      )}

      <div className="farmer-order-list">
        {orders.map((order) => (
          <article
            className="farmer-order-card"
            key={order.itemId}
          >
            <div>
              <h3>{order.productName || "Product unavailable"}</h3>

              <p>Order ID: {order.orderId ?? "Not available"}</p>

              <p>Quantity: {order.quantity ?? "Not available"}</p>

              <p>Price: ₹{order.price ?? "Not available"}</p>

              <p>
                Delivery Address:{" "}
                {order.deliveryAddress || "Not available"}
              </p>

              <p>
                Order Date:{" "}
                {order.orderDate &&
                !Number.isNaN(Date.parse(order.orderDate))
                  ? new Date(order.orderDate).toLocaleString()
                  : "Not available"}
              </p>

              <p>
                Status:{" "}
                <strong>{order.status || "Unknown"}</strong>
              </p>
            </div>

            {order.status === "PLACED" && (
              <div className="farmer-order-actions">
                <button
                  type="button"
                  onClick={() =>
                    updateOrderStatus(order.itemId, "ACCEPTED")
                  }
                  disabled={updatingItemId !== null}
                  aria-label={`Accept order item ${order.itemId}`}
                >
                  {updatingItemId === order.itemId
                    ? "Updating..."
                    : "Accept"}
                </button>

                <button
                  type="button"
                  onClick={() =>
                    updateOrderStatus(order.itemId, "REJECTED")
                  }
                  disabled={updatingItemId !== null}
                  aria-label={`Reject order item ${order.itemId}`}
                >
                  {updatingItemId === order.itemId
                    ? "Updating..."
                    : "Reject"}
                </button>
              </div>
            )}
          </article>
        ))}
      </div>
    </section>
  );
}

export default FarmerOrders;
