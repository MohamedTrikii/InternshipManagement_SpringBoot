package spring.stages.service;

// Action refusée par le workflow du stage (passage d'un état à un autre interdit, stage clôturé...).
// Le message est affiché à l'utilisateur.
public class WorkflowException extends RuntimeException
{
	private static final long serialVersionUID = 1L;

	public WorkflowException(String message)
	{
		super(message);
	}
}
