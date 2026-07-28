import { useState } from "react";
import axios from "axios";

function ReturnForm() {
  const [orderId, setOrderId] = useState("");
  const [reason, setReason] = useState("");

  const handleSubmit = async () => {
    const returnData = {
      orderId: Number(orderId),
      items: [
        {
          orderItemId: 1,
          quantity: 1,
          condition: "DAMAGED",
        },
      ],
      reason: reason,
    };

    try {
      const response = await axios.post(
        "http://localhost:8080/api/returns",
        returnData
      );

      console.log(response.data);
      alert("Return request created successfully!");
      window.location.reload();
    } catch (error) {
      console.log(error);
      alert(
        JSON.stringify(error.response?.data || error.message)
      );
    }
  };

  return (
    <div>
      <h2>Create Return Request</h2>

      <div>
        <label>Order ID: </label>
        <input
          type="number"
          value={orderId}
          onChange={(e) => setOrderId(e.target.value)}
        />
      </div>

      <br />

      <div>
        <label>Reason: </label>
        <input
          type="text"
          value={reason}
          onChange={(e) => setReason(e.target.value)}
        />
      </div>

      <br />

      <button onClick={handleSubmit}>
        Submit Return
      </button>
    </div>
  );
}

export default ReturnForm;