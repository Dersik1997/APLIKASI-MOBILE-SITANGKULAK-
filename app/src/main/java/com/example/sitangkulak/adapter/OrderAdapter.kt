package com.example.sitangkulak.adapter

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.sitangkulak.admin.OrderDetailActivity
import com.example.sitangkulak.R
import com.example.sitangkulak.model.Order

class OrderAdapter(private val orderList: List<Order>) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val txtId: TextView = v.findViewById(R.id.lblOrderId)
        val txtStatus: TextView = v.findViewById(R.id.lblStatus)
        val txtName: TextView = v.findViewById(R.id.lblBuyerName)
        val txtTotal: TextView = v.findViewById(R.id.lblTotalPrice)
        val btnDetail: Button = v.findViewById(R.id.btnViewDetail)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_common_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orderList[position]
        holder.txtId.text = "ID: #${order.orderId.takeLast(8)}"
        holder.txtName.text = "Pembeli: ${order.buyerName}"
        holder.txtTotal.text = "Total: ${order.total}"
        holder.txtStatus.text = order.status

        when(order.status) {
            "Menunggu Konfirmasi" -> holder.txtStatus.setTextColor(Color.RED)
            "Diproses" -> holder.txtStatus.setTextColor(Color.BLUE)
            "Dalam Perjalanan" -> holder.txtStatus.setTextColor(Color.parseColor("#E64A19"))
            "Selesai" -> holder.txtStatus.setTextColor(Color.parseColor("#1B5E20"))
        }

        holder.btnDetail.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, OrderDetailActivity::class.java)
            intent.putExtra("ORDER_ID", order.orderId)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = orderList.size
}