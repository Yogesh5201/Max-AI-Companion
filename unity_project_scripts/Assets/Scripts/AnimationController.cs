using UnityEngine;

public class AnimationController : MonoBehaviour
{
    public Animator animator;
    
    // Animation Hash IDs for performance
    private int isWalkingHash;
    private int isSittingHash;
    
    void Start()
    {
        if (animator == null)
            animator = GetComponent<Animator>();
            
        isWalkingHash = Animator.StringToHash("isWalking");
        isSittingHash = Animator.StringToHash("isSitting");
    }
    
    public void Walk(bool walk)
    {
        if (animator != null)
            animator.SetBool(isWalkingHash, walk);
    }
    
    public void Sit(bool sit)
    {
        if (animator != null)
            animator.SetBool(isSittingHash, sit);
    }
    
    // Breathing is typically handled automatically by the idle animation loop
}
