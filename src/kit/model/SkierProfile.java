package kit.model;

import java.util.EnumSet;
import java.util.Set;

import kit.model.Enums.Difficulty;
import kit.model.Enums.Goal;
import kit.model.Enums.Skill;
import kit.model.Enums.Surface;

/**
 * Stores the skier's skill level, optimization goal, and slope preferences.
 * Preferences are tracked as liked/disliked sets for difficulty and surface.
 * The flags {@code skillSet} and {@code goalSet} record whether the user has
 * explicitly configured those values (required before calling {@code plan}).
 *
 * @author uiumq
 */
public class SkierProfile {

    /**
     * The current skill level; default is BEGINNER.
     */
    private Skill skill;

    /**
     * The current optimization goal; default is DISTANCE.
     */
    private Goal goal;

    /**
     * Whether a skill level has been explicitly set by the user.
     */
    private boolean skillSet;

    /**
     * Whether an optimization goal has been explicitly set by the user.
     */
    private boolean goalSet;

    /**
     * Difficulty levels the skier has expressed a positive preference for.
     */
    private final Set<Difficulty> likedDifficulties;

    /**
     * Surface conditions the skier has expressed a positive preference for.
     */
    private final Set<Surface> likedSurfaces;

    /**
     * Difficulty levels the skier has expressed a negative preference for.
     */
    private final Set<Difficulty> dislikedDifficulties;

    /**
     * Surface conditions the skier has expressed a negative preference for.
     */
    private final Set<Surface> dislikedSurfaces;

    /**
     * Constructs a default SkierProfile with no preferences, skill, or goal
     * set.
     */
    public SkierProfile() {
        this.skill = Skill.BEGINNER;
        this.goal = Goal.DISTANCE;
        this.skillSet = false;
        this.goalSet = false;
        this.likedDifficulties = EnumSet.noneOf(Difficulty.class);
        this.likedSurfaces = EnumSet.noneOf(Surface.class);
        this.dislikedDifficulties = EnumSet.noneOf(Difficulty.class);
        this.dislikedSurfaces = EnumSet.noneOf(Surface.class);
    }

    /**
     * Returns the current skill level.
     *
     * @return the Skill.
     */
    public Skill getSkill() {
        return skill;
    }

    /**
     * Sets the skill level and marks it as explicitly configured.
     *
     * @param newSkill the new skill level.
     */
    public void setSkill(final Skill newSkill) {
        this.skill = newSkill;
        this.skillSet = true;
    }

    /**
     * Returns the current optimization goal.
     *
     * @return the Goal.
     */
    public Goal getGoal() {
        return goal;
    }

    /**
     * Sets the optimization goal and marks it as explicitly configured.
     *
     * @param newGoal the new goal.
     */
    public void setGoal(final Goal newGoal) {
        this.goal = newGoal;
        this.goalSet = true;
    }

    /**
     * Returns whether a skill level has been explicitly set.
     *
     * @return true if {@code setSkill} has been called at least once.
     */
    public boolean isSkillSet() {
        return skillSet;
    }

    /**
     * Returns whether an optimization goal has been explicitly set.
     *
     * @return true if {@code setGoal} has been called at least once.
     */
    public boolean isGoalSet() {
        return goalSet;
    }

    /**
     * Records a positive preference for the given difficulty. Removes the
     * difficulty from disliked if it was previously disliked.
     *
     * @param difficulty the difficulty to like.
     */
    public void likeDifficulty(final Difficulty difficulty) {
        dislikedDifficulties.remove(difficulty);
        likedDifficulties.add(difficulty);
    }

    /**
     * Records a positive preference for the given surface. Removes the surface
     * from disliked if it was previously disliked.
     *
     * @param surface the surface to like.
     */
    public void likeSurface(final Surface surface) {
        dislikedSurfaces.remove(surface);
        likedSurfaces.add(surface);
    }

    /**
     * Records a negative preference for the given difficulty. Removes the
     * difficulty from liked if it was previously liked.
     *
     * @param difficulty the difficulty to dislike.
     */
    public void dislikeDifficulty(final Difficulty difficulty) {
        likedDifficulties.remove(difficulty);
        dislikedDifficulties.add(difficulty);
    }

    /**
     * Records a negative preference for the given surface. Removes the surface
     * from liked if it was previously liked.
     *
     * @param surface the surface to dislike.
     */
    public void dislikeSurface(final Surface surface) {
        likedSurfaces.remove(surface);
        dislikedSurfaces.add(surface);
    }

    /**
     * Resets all preferences to neutral by clearing all liked and disliked
     * sets. The skill level and goal are not affected.
     */
    public void resetPreferences() {
        likedDifficulties.clear();
        likedSurfaces.clear();
        dislikedDifficulties.clear();
        dislikedSurfaces.clear();
    }

    /**
     * Returns the set of liked difficulty levels.
     *
     * @return the liked difficulties.
     */
    public Set<Difficulty> getLikedDifficulties() {
        return likedDifficulties;
    }

    /**
     * Returns the set of liked surface conditions.
     *
     * @return the liked surfaces.
     */
    public Set<Surface> getLikedSurfaces() {
        return likedSurfaces;
    }

    /**
     * Returns the set of disliked difficulty levels.
     *
     * @return the disliked difficulties.
     */
    public Set<Difficulty> getDislikedDifficulties() {
        return dislikedDifficulties;
    }

    /**
     * Returns the set of disliked surface conditions.
     *
     * @return the disliked surfaces.
     */
    public Set<Surface> getDislikedSurfaces() {
        return dislikedSurfaces;
    }
}
