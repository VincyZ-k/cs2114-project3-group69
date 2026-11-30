# Individual Reflection — Wenxin Zhang

Our project changed from an amusement park ride simulator to a laundromat simulator. Both ideas used FIFO queues, but the laundromat needed three separate queues for large washers, small washers, and dryers. The main change after our specification was automatic wash-to-dry transfer. Instead of asking users to register for drying separately, we added an option during registration that lets the model transfer them after washing.

I worked on the machine types, machine state, and laundry model, along with their tests. For automatic drying, I also modified Visitor, the view, and the controller. We added a drying preference to Visitor and an overloaded requestMachine method while keeping the original method available. This preserved existing calls and allowed us to introduce the feature gradually.

At the beginning of the project, I understood separation of concerns mainly as putting code into different classes. Now I understand that the important part is deciding which class owns each rule. For example, displaying a checkbox belongs in the view, but deciding whether a visitor receives a dryer or joins its queue belongs in the model. Simply placing code in separate files would not help if the interface still made scheduling decisions.

MVC helped us add automatic drying without changing LinkedQueue, Machine, or MachineType. Their existing responsibilities were sufficient. The model could also be tested without opening the interface, making it easier to check FIFO behavior, invalid input, and transfers when all dryers were occupied.

MVC also required coordination. Adding one checkbox involved passing information through the view and controller, storing it in Visitor, and using it in the model. Updating only the model would not make the feature available to users. This made interface consistency an important part of our teamwork.

One limitation I learned to distinguish from a bug was manual cycle completion. Each Finish action ends the current visitor’s cycle, so consecutive actions can finish different visitors. Our program does not simulate elapsed time. Explaining that behavior clearly helped me understand the difference between what the program guarantees and what a user might expect.

I used ChatGPT throughout the project to brainstorm ideas, refine the laundromat simulator’s scope, define the MVP and stretch goal, and review class design and MVC boundaries. It helped generate and review Java methods, explain code, write Javadoc comments, suggest and draft tests, and connect automatic drying across the model, view, and controller. I also used it to draft README reflections and GenAI acknowledgments.