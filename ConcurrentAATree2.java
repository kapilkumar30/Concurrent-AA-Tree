
import java.util.concurrent.locks.ReentrantLock;

public class ConcurrentAATree2{

 static Node nil = new Node();
volatile static Node root;
//volatile int count=0;
final Node min;
volatile boolean stop = false;
private MaintenanceThread mainThd;			    
    public ConcurrentAATree2() {
        	root = new Node(Integer.MAX_VALUE-1, nil);
		root.right = new Node(Integer.MAX_VALUE, nil);
		root.left = new Node(Integer.MIN_VALUE, nil);
		root.left.parent=root;
		root.right.parent=root;
		root.pred=root.left;
		root.succ=root.right;
		root.left.succ=root;
		root.right.pred=root;
		root.level=2;
		min=root.left;
		this.startMaintenance();
                    }
private class MaintenanceThread extends Thread {
		ConcurrentAATree2 m;

		MaintenanceThread(ConcurrentAATree2 m) {
			this.m = m;
		}

		public void run() {
			m.doMaintenance();
		}
	}

public boolean startMaintenance() {
		this.stop = false;

		mainThd = new MaintenanceThread(this);

		mainThd.start();

		return true;
	}
boolean doMaintenance() {
		 		
		while (!stop) {
			
			reConTree();
			
		}
		return true;
		}

void reConTree()
{

Node node = nil, parent = nil, Lnode;
    Node pred, succ;
int val;
node=min;
node=node.succ;
val=node.value;
while(val != Integer.MAX_VALUE)
  {

    if(node.mark==true)
	{
	while(node.value>=val){node=node.pred;}
	 while(node.value<val){node=node.succ;}
	while (true) {

		if(!node.tryLock()){ continue; }
        
		parent=node.parent;
if(node.value==Integer.MAX_VALUE-1 && node.value==Integer.MAX_VALUE && node.value==Integer.MIN_VALUE){node.treeUnlock(); break;}
		
	 	if(node.left==nil && node.right==nil && parent.right==node && parent.level==node.level)
		{
		
	pred=node.value>=val?node.pred:node;
	if(!pred.trySuccLock()){node.treeUnlock(); continue;}
	succ=pred.succ;
	if(val>pred.value && val<=succ.value){
	if(!succ.trySuccLock()){pred.succUnlock(); node.treeUnlock(); continue;}
	if(succ.value!=node.value) { succ.succUnlock(); pred.succUnlock(); node.treeUnlock(); succ.mark=false; break; }
	node=succ;
	if(!parent.tryLock()){ succ.succUnlock(); pred.succUnlock(); node.treeUnlock(); continue; }
		adjustLogicalOrdering(node);
		succ.succUnlock();
		pred.succUnlock();
		parent.right=nil;
		parent.treeUnlock();
            	node.treeUnlock();
		//count++;
		break;}else{pred.succUnlock(); node.treeUnlock(); break;}
           } 
 
	else if(parent.level==2 && parent.parent.level==2 && parent.left==node && parent.right!=nil && parent.right.right==nil)
		{
		
		pred=node.value>=val?node.pred:node;
	if(!pred.trySuccLock()){node.treeUnlock(); continue;}
	succ=pred.succ;
	if(val>pred.value && val<=succ.value){
	if(!succ.trySuccLock()){pred.succUnlock(); node.treeUnlock(); continue;}
	if(succ.value!=val) { succ.succUnlock(); pred.succUnlock(); node.treeUnlock(); succ.mark=false; break; }
	node=succ;
	parent=node.parent;
	if(!parent.tryLock()){ succ.succUnlock(); pred.succUnlock(); node.treeUnlock(); continue; }
	if(!parent.parent.tryLock()){ parent.treeUnlock(); succ.succUnlock(); pred.succUnlock(); node.treeUnlock(); continue; }
	if(!parent.right.tryLock()){parent.parent.treeUnlock();parent.treeUnlock(); succ.succUnlock(); pred.succUnlock();  node.treeUnlock(); continue; }
	
	
	adjustLogicalOrdering(node);
        parent.left=nil;
	 parent.level=1;
	
	succ.succUnlock(); 
	pred.succUnlock();
	parent.parent.treeUnlock();
	parent.right.treeUnlock();
	parent.treeUnlock();
	node.treeUnlock();
	
	//count++;
	break;
	}else{pred.succUnlock(); node.treeUnlock(); break;}}

else if(node.left==nil && node.right!=nil && parent.left==node && parent.level==2)
	{
	
		pred=node.value>=val?node.pred:node;
	if(!pred.trySuccLock()){node.treeUnlock(); continue;}
	succ=pred.succ;
	if(val>pred.value && val<=succ.value){
	if(!succ.trySuccLock()){pred.succUnlock(); node.treeUnlock(); continue;}
	if(succ.value!=val) { succ.succUnlock(); pred.succUnlock(); node.treeUnlock(); succ.mark=false; break; }
	node=succ;
	parent=node.parent;
	if(!parent.tryLock()){ succ.succUnlock(); pred.succUnlock(); node.treeUnlock(); continue; }
	//Lnode[1]=parent;
	if(!node.right.tryLock()){parent.treeUnlock(); succ.succUnlock(); pred.succUnlock();  node.treeUnlock(); continue; }
	Lnode=node.right;
	node.value=node.right.value;
	
	node.succ=parent;
	parent.pred=node;
        
	node.right=nil;
	succ.succUnlock(); 
	pred.succUnlock();
	Lnode.treeUnlock();
	parent.treeUnlock();
	node.treeUnlock();
	//count++;
	break;
	}else{pred.succUnlock(); node.treeUnlock(); break;}}
    else if(node.left==nil && node.right!=nil && parent.right==node && parent.level==2)
	{
	
	succ=node.right.succ;	
	if(!succ.trySuccLock()){node.treeUnlock(); continue;}
	
	parent=node.parent;
	if(!parent.tryLock()){ succ.succUnlock(); node.treeUnlock(); continue; }
	//Lnode[1]=parent;
	if(!node.right.tryLock()){parent.treeUnlock(); succ.succUnlock();  node.treeUnlock(); continue; }
	Lnode=node.right;
	node.value=node.right.value;
	succ.pred=node;
	node.succ=succ;
	
        
	node.right=nil;
	succ.succUnlock(); 
	
	Lnode.treeUnlock();
	parent.treeUnlock();
	node.treeUnlock();
	
	//count++;
	break;
	}      
    
	else{ 
    node.treeUnlock();}
    break;
 }
} 
  node=node.succ;
 val=node.value;
  }

return ;
}

Node skewAndsplit(Node p){
		Node q, parent, Nparent=nil;
		Node [] Lnode = {nil, nil, nil, nil, nil, nil};
		
			while(true){
				
				if(p==nil){return p;}
				if(p.isTreeLockedByCurrentThread()==false){
				if(!p.tryLock()){ continue; }}
				Lnode[0]=p;	
				 
				if((p.left!=nil && p.left.level==p.level) && (p.right.level==p.left.level)){
					if(!p.left.tryLock()){Lnode[0].treeUnlock(); continue; }
					Lnode[1]=p.left;
					if(!p.right.tryLock()){Lnode[1].treeUnlock(); Lnode[0].treeUnlock(); continue; }
					Lnode[2]=p.right;
					p.level=p.level+1;
					
				for(int i=0; i<3; i++){if(Lnode[i]!=nil && Lnode[i].isTreeLockedByCurrentThread()==true){Lnode[i].treeUnlock();}}
					
					return p;

				}
		
		else if(p.left!=nil && p.left.level==p.level){
				

				if(p.left.right!=nil){
					if(!p.left.right.tryLock()){ 
						Lnode[0].treeUnlock();
						continue;
					}
				Lnode[1]=p.left.right;
				}
				if(!p.left.tryLock()){ 
					try{ if(p.left.right!=nil) { Lnode[1].treeUnlock();}
				       	Lnode[0].treeUnlock(); continue; }catch (Exception e) { 
						 }

				}
				Lnode[2]=p.left;
				parent=p.parent;
				if(parent!=nil){
					if(parent.isTreeLockedByCurrentThread()==false){
					if(!parent.tryLock()){
					if(p.left.isTreeLockedByCurrentThread()==true){p.left.treeUnlock();} 
				if(p.left.right!=nil){ Lnode[1].treeUnlock(); } 
					
				       	Lnode[0].treeUnlock();
					continue;}}
				Lnode[3]=parent;}

				q=p.left;  // Rotate Right
				p.left=q.right; 
				q.right=p;
				if(parent!=nil) { updateChild(parent,p,q); }
				else { root=q; q.parent=nil; }
				p.parent=q;
				if(p.left!=nil) { p.left.parent=p;  }	
					
				for(int i=0; i<4; i++){if(Lnode[i]!=nil && Lnode[i].isTreeLockedByCurrentThread()==true){Lnode[i].treeUnlock();}}
				
				return q;		
		}
   else if(p.right.right!=nil && p.right.right.level==p.level)
	{
		
			if(p.right==nil) { Lnode[0].treeUnlock(); return p; }
		     	
				if(p.right.right!=nil && !p.right.tryLock()){ Lnode[0].treeUnlock(); continue; }
				
				else{		Lnode[1]=p.right;
						if(p.right.right!=nil && !p.right.right.tryLock()){ 
						Lnode[1].treeUnlock(); if(p!=nil){Lnode[0].treeUnlock();} continue;
					}
					Lnode[2]=p.right.right;
					if(p.right.left!=nil){
						if(!p.right.left.tryLock()){ 
						Lnode[2].treeUnlock();
						Lnode[1].treeUnlock(); Lnode[0].treeUnlock();
						 continue;
						}
					Lnode[3]=p.right.left;	
					}
					parent=p.parent;
					if(parent!=nil){
						if(parent.isTreeLockedByCurrentThread()==false){
						if(!parent.tryLock()){
						if(p.right.left!=nil) {Lnode[3].treeUnlock();}
							Lnode[2].treeUnlock();
							Lnode[1].treeUnlock();
							Lnode[0].treeUnlock();
							continue;
						}}
						Lnode[4]=parent;
					}				      
					
				       	q=p.right;
				 	p.right=q.left;
					q.left=p;
						
					if(parent!=nil){updateChild(parent,p,q);  }
					else{ root=q; q.parent=nil; }
					p.parent=q;
					if(p.right!=nil){ p.right.parent=p;  }
					if(q.level<q.parent.level){q.level=q.level+1;}
					
					
					for(int i=0; i<5; i++){if(Lnode[i]!=nil && Lnode[i].isTreeLockedByCurrentThread()==true){Lnode[i].treeUnlock();}}
				
					return q;	
				
			}
		}
 else{ if(p.isTreeLockedByCurrentThread()==true){p.treeUnlock();}  return p;}
	
    }
}



public int height_of_Tree(Node node)
	{
		if(node!=nil)
		{
		int leftHeight=0, rightHeight=0;
			if(node.left!=nil){ leftHeight=height_of_Tree(node.left)+1; }
			if(node.right!=nil){rightHeight=height_of_Tree(node.right)+1;}
			return leftHeight>rightHeight?leftHeight:rightHeight;
		}
		return 0;
	}

	public void updateChild(Node parent, Node node, Node child){
		if(parent.left==node){ parent.left=child; }
		else{ parent.right=child; }
		if(child!=nil){ child.parent=parent; }
	}
	

	public boolean invariantsChecking(){
	return invariantsChecking(root);
	}

	public boolean invariantsChecking(Node T)
	{
		if(T!=nil)
		{
		// Level of every leaf node is one
		if(T.left==nil && T.right==nil && T.level!=1){ System.out.println("Invariant one failed");return false; }	
		//Level of every left child is exactly one less than that of its parent
		if(T.left!=nil && T.left.level+1!=T.level){System.out.println("Invariant two failed"); return false; }
		//level of every right child is equal to or one less than that of its grand parent
		if(T.right!=nil && T.right.level!=T.level && T.right.level+1!=T.level){System.out.println("Invariant three failed"); return false; }
		//Level of every grandchild strictly less than that of its grandparent
		if(T.parent!=nil){
			if(T.left!=nil && T.left.level>=T.parent.level){System.out.println("Invariant four failed"); return false; }
			if(T.right!=nil && T.right.level>=T.parent.level){System.out.println("Invariant five failed"); return false; }
			}
		//  Every Node of level greater than one, has two children
		if(T.level>1 && (T.left==nil || T.right==nil)){System.out.println("Invariant six failed"); return false; }

		invariantsChecking(T.left);
		invariantsChecking(T.right);
		}
	return true;
	}

 
Node search(int val, Node node)
	{
		//Node node=root;
		Node child;
		while(true)
		{	
			if(node.value==val) { return node; }
			child=node.value<val?node.right:node.left;
			if(child==nil) return node;
			node=child;
		}		
	}




boolean insert(int val){
	Node pred, succ, node, newNode, parent, n1;
	
	while(true)
	{
		
		node=search(val, root);
		
               if(!node.tryLock()){  continue;}
		if(node.value==val){
			if( node.mark==true){node.mark=false; node.treeUnlock();  return true;}
			else{node.treeUnlock(); return false;}
		}
		parent=node.parent;
		pred=node.value>=val?node.pred:node;
		if(!pred.trySuccLock()){  node.treeUnlock();  continue;}
		succ=pred.succ;
		if(!succ.trySuccLock()){ pred.succUnlock(); node.treeUnlock();  continue;}
		 
		if(val>pred.value && val<=succ.value){
			
			if(succ.value==val) {
				 
				succ.succUnlock();
			       	pred.succUnlock(); 
				node.treeUnlock(); 
				
				return false; 
			}
			else if((val<node.value && node.left!=nil) || (val>node.value && node.right!=nil)) {
				
				succ.succUnlock();
				pred.succUnlock(); 
				node.treeUnlock();  continue;
			}
			else{
			
      				newNode= new Node(val, nil);
					newNode.succ=succ;
					newNode.pred=pred;
					succ.pred=newNode;
					pred.succ=newNode;
					succ.succUnlock();
					pred.succUnlock();	
			// Create and Insert
			if(val<node.value && node.left==nil){
				
				//Updating Physical Ordering
				node.left=newNode;
				newNode.parent=node;
				
			}
			else if(val>node.value && node.right==nil) { 
						
			//Updating Physical Ordering
			node.right=newNode;
			newNode.parent=node;
			
			}
		   }
			
		} else{ succ.succUnlock(); pred.succUnlock(); node.treeUnlock(); 
			
			 return false;}
	
	break;

       }
			do{
				node=skewAndsplit(node);
				if(node==nil){break;}
				if(node.parent!=nil){ node=node.parent; }
				else{    break; }
			}while(true);
			

			return true;	
}



public boolean remove(int val) {
    Node node = nil, parent = nil, node1=nil;
    Node pred, succ;
	
	Node Lnode;
    while (true) {
        node = search(val, root);
	while(node.value>=val){node=node.pred;}
	 while(node.value<val){node=node.succ;}
	if(node.value!=val || node.mark==true){return false;}
	
	if(!node.tryLock()){ continue; }
        parent=node.parent;
		
	   if(node.left==nil && node.right==nil && parent.right==node && parent.level==node.level)
		{
	 
	pred=node.value>=val?node.pred:node;
	if(!pred.trySuccLock()){node.treeUnlock(); continue;}
	succ=pred.succ;
	if(val>pred.value && val<=succ.value){
	if(!succ.trySuccLock()){pred.succUnlock(); node.treeUnlock(); continue;}
	if(succ.value!=node.value) { succ.succUnlock(); pred.succUnlock(); node.treeUnlock(); succ.mark=false; return false; }
	node=succ;
	if(!parent.tryLock()){ succ.succUnlock(); pred.succUnlock(); node.treeUnlock(); continue; }
		adjustLogicalOrdering(node);
		succ.succUnlock();
		pred.succUnlock();
		parent.right=nil;
		parent.treeUnlock();
            	node.treeUnlock();
		
		return true;}else{pred.succUnlock(); node.treeUnlock(); return false;}
           } 	


	  else if(node.left==nil && node.right!=nil && parent.left==node && parent.level==2)
	{
	 
		pred=node.value>=val?node.pred:node;
	if(!pred.trySuccLock()){node.treeUnlock(); continue;}
	succ=pred.succ;
	if(val>pred.value && val<=succ.value){
	if(!succ.trySuccLock()){pred.succUnlock(); node.treeUnlock(); continue;}
	if(succ.value!=val) { succ.succUnlock(); pred.succUnlock(); node.treeUnlock(); succ.mark=false; return false; }
	node=succ;
	parent=node.parent;
	if(!parent.tryLock()){ succ.succUnlock(); pred.succUnlock(); node.treeUnlock(); continue; }
	//Lnode[1]=parent;
	if(!node.right.tryLock()){parent.treeUnlock(); succ.succUnlock(); pred.succUnlock();  node.treeUnlock(); continue; }
	Lnode=node.right;
	node.value=node.right.value;
	
	node.succ=parent;
	parent.pred=node;
        
	node.right=nil;
	succ.succUnlock(); 
	pred.succUnlock();
	Lnode.treeUnlock();
	parent.treeUnlock();
	node.treeUnlock();
	
	return true;}else{pred.succUnlock(); node.treeUnlock(); return false;} }

           else if(node.left==nil && node.right!=nil && parent.right==node && parent.level==2)
	{
	 
	succ=node.right.succ;	
	if(!succ.trySuccLock()){node.treeUnlock(); continue;}
	
	parent=node.parent;
	if(!parent.tryLock()){ succ.succUnlock(); node.treeUnlock(); continue; }
	//Lnode[1]=parent;
	if(!node.right.tryLock()){parent.treeUnlock(); succ.succUnlock();  node.treeUnlock(); continue; }
	Lnode=node.right;
	node.value=node.right.value;
	succ.pred=node;
	node.succ=succ;
	
        
	node.right=nil;
	succ.succUnlock(); 
	
	Lnode.treeUnlock();
	parent.treeUnlock();
	node.treeUnlock();
	
	
	return true;
	} 
	else if(parent.level==2 && parent.parent.level==2 && parent.left==node && parent.right!=nil && parent.right.right==nil)
		{
		pred=node.value>=val?node.pred:node;
	if(!pred.trySuccLock()){node.treeUnlock(); continue;}
	succ=pred.succ;
	if(val>pred.value && val<=succ.value){
	if(!succ.trySuccLock()){pred.succUnlock(); node.treeUnlock(); continue;}
	if(succ.value!=val) { succ.succUnlock(); pred.succUnlock(); node.treeUnlock(); succ.mark=false; return false;}
	node=succ;
	parent=node.parent;
	if(!parent.tryLock()){ succ.succUnlock(); pred.succUnlock(); node.treeUnlock(); continue; }
	if(!parent.parent.tryLock()){ parent.treeUnlock(); succ.succUnlock(); pred.succUnlock(); node.treeUnlock(); continue; }
	if(!parent.right.tryLock()){parent.parent.treeUnlock();parent.treeUnlock(); succ.succUnlock(); pred.succUnlock();  node.treeUnlock(); continue; }
	
	
	adjustLogicalOrdering(node);
        parent.left=nil;
	 parent.level=1;
	
	succ.succUnlock(); 
	pred.succUnlock();
	parent.parent.treeUnlock();
	parent.right.treeUnlock();
	parent.treeUnlock();
	node.treeUnlock();
	

	return true;
	}else{pred.succUnlock(); node.treeUnlock(); return false;}}

	else{
        node.mark = true;
            node.treeUnlock();           
    return true;}
}
 }


void adjustLogicalOrdering(Node succ)
{
	Node newPred, newSucc;
	newPred=succ.pred;
	newSucc=succ.succ;
	newSucc.pred=succ.pred;
	newPred.succ=succ.succ;
}


    // Contains method equals to contains method in Binary Search Tree
    boolean contains(int value) {
    Node current =search(value,root);
	while(current.value>value){current=current.pred;}
	while(current.value<value){current=current.succ;}
	if(current.value==value){return !current.mark;}
	 return false;
	
    }

}
class Node {
        int value;
        volatile int level;
	volatile boolean mark;
	volatile Node left, right, parent, pred, succ;
	volatile ReentrantLock succLock;
	volatile ReentrantLock treeLock;
	
	public Node() {
            this.value = 0;
            this.level = 0;
	   this.mark=false;
	   this.left=this;
	   this.right=this;
	   this.parent=this;
	   this.pred=this;
	   this.succ=this;
	   this.succLock=new ReentrantLock();
	   this.treeLock=new ReentrantLock();
	   		
        }

public Node(int value, Node nil) {
            this.value = value;
            this.level = 1;
	   this.mark=false;	    
	   this.left=nil;
	   this.right=nil;
	   this.parent=nil;	
	   this.pred=nil;
	   this.succ=nil;
	
			this.succLock=new ReentrantLock();
			this.treeLock=new ReentrantLock();
				
        }      
void treeLock() { treeLock.lock(); }
		void treeUnlock(){ treeLock.unlock(); }
		boolean tryLock(){ return treeLock.tryLock(); }
		void succLock(){ succLock.lock(); }
		void succUnlock(){ succLock.unlock(); }
		boolean trySuccLock(){ return succLock.tryLock(); }
		boolean isTreeLockedByCurrentThread() {
        return treeLock.isHeldByCurrentThread(); }
    		boolean issuccLockedByCurrentThread() {
        return succLock.isHeldByCurrentThread(); }
    }
