import { useEffect, useState } from "react";
import axios from "axios";

function ReturnList() {

  const [returns, setReturns] = useState([]);

  useEffect(() => {
    getReturns();
  }, []);


  const getReturns = async () => {
    try {

      const response = await axios.get(
        "http://localhost:8080/api/returns"
      );

      setReturns(response.data);

    } catch (error) {

      console.log(error);
      alert("Error loading returns");

    }
  };


  // Approve Return
  const approveReturn = async (id) => {

    try {

      await axios.patch(
        `http://localhost:8080/api/returns/${id}/approve`
      );

      alert("Return approved successfully!");

      getReturns();

    } catch (error) {

      console.log(error);

      alert(
        error.response?.data?.message ||
        "Error approving return"
      );

    }

  };


  // Reject Return
  const rejectReturn = async (id) => {

    try {

      await axios.patch(
        `http://localhost:8080/api/returns/${id}/reject`,
        {
          rejectionReason: "Product does not meet return policy"
        }
      );

      alert("Return rejected successfully!");

      getReturns();

    } catch (error) {

      console.log(error);

      alert(
        error.response?.data?.message ||
        "Error rejecting return"
      );

    }

  };


  // Mark Item Received
  const markReceived = async (id) => {

    try {

      await axios.patch(
        `http://localhost:8080/api/returns/${id}/mark-received`
      );

      alert("Item received successfully!");

      getReturns();

    } catch (error) {

      console.log(error);

      alert(
        error.response?.data?.message ||
        "Error marking item received"
      );

    }

  };


  // Initiate Refund
  const initiateRefund = async (id) => {

    console.log("Refund button clicked. ID:", id);

    try {

      await axios.post(
        `http://localhost:8080/api/returns/${id}/refund`,
        {
          method: "ORIGINAL_PAYMENT"
        }
      );


      alert("Refund initiated successfully!");

      getReturns();


    } catch (error) {

      console.log(error);

      alert(
        error.response?.data?.message ||
        "Error initiating refund"
      );

    }

  };


  return (

    <div>

      <h2>All Return Requests</h2>


      <table border="1">

        <thead>

          <tr>

            <th>ID</th>

            <th>Order ID</th>

            <th>Customer ID</th>

            <th>Status</th>

            <th>Action</th>

          </tr>

        </thead>


        <tbody>


          {returns.map((item) => (

            <tr key={item.id}>


              <td>{item.id}</td>


              <td>{item.orderId}</td>


              <td>{item.customerId}</td>


              <td>{item.status}</td>


              <td>


                <button
                  onClick={() => approveReturn(item.id)}
                >
                  Approve
                </button>


                <button
                  onClick={() => rejectReturn(item.id)}
                >
                  Reject
                </button>


                <button
                  onClick={() => markReceived(item.id)}
                >
                  Mark Received
                </button>


                <button
                  onClick={() => initiateRefund(item.id)}
                >
                  Refund
                </button>


              </td>


            </tr>

          ))}


        </tbody>


      </table>


    </div>

  );

}


export default ReturnList;