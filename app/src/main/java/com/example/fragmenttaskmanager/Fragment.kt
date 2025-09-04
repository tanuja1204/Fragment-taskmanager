package com.example.fragmenttaskmanager
import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.Button
import android.widget.TextView

class TaskManagerFragment : Fragment() {

    private val tasks = mutableListOf<Task>()
    private lateinit var adapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_task_manager, container, false)

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewTasks)
        val buttonAdd = view.findViewById<Button>(R.id.buttonAddTask)

        adapter = TaskAdapter(tasks,
            onEditClick = { position -> showEditTaskDialog(position) },
            onDeleteClick = { position -> deleteTask(position) }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        buttonAdd.setOnClickListener {
            showAddTaskDialog()
        }

        return view
    }

    private fun showAddTaskDialog() {
        val input = EditText(requireContext())
        input.inputType = InputType.TYPE_CLASS_TEXT

        AlertDialog.Builder(requireContext())
            .setTitle("Add Task")
            .setView(input)
            .setPositiveButton("Add") { dialog, _ ->
                val taskTitle = input.text.toString().trim()
                if (taskTitle.isNotEmpty()) {
                    tasks.add(Task(taskTitle))
                    adapter.notifyItemInserted(tasks.size - 1)
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
            .show()
    }

    private fun showEditTaskDialog(position: Int) {
        val input = EditText(requireContext())
        input.inputType = InputType.TYPE_CLASS_TEXT
        input.setText(tasks[position].title)

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Task")
            .setView(input)
            .setPositiveButton("Save") { dialog, _ ->
                val taskTitle = input.text.toString().trim()
                if (taskTitle.isNotEmpty()) {
                    tasks[position].title = taskTitle
                    adapter.notifyItemChanged(position)
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
            .show()
    }

    private fun deleteTask(position: Int) {
        tasks.removeAt(position)
        adapter.notifyItemRemoved(position)
    }

    class TaskAdapter(
        private val tasks: List<Task>,
        private val onEditClick: (Int) -> Unit,
        private val onDeleteClick: (Int) -> Unit
    ) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

        inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val titleTextView: TextView = itemView.findViewById(R.id.textViewTaskTitle)
            val editButton: Button = itemView.findViewById(R.id.buttonEdit)
            val deleteButton: Button = itemView.findViewById(R.id.buttonDelete)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_task, parent, false)
            return TaskViewHolder(view)
        }

        override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
            val task = tasks[position]
            holder.titleTextView.text = task.title
            holder.editButton.setOnClickListener { onEditClick(position) }
            holder.deleteButton.setOnClickListener { onDeleteClick(position) }
        }

        override fun getItemCount(): Int = tasks.size
    }
}