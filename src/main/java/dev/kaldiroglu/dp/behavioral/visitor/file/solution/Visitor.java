package dev.kaldiroglu.dp.behavioral.visitor.file.solution;

public interface Visitor {
	
	public boolean visit(TextFile file);
	
	public boolean visit(XMLFile file);

}
