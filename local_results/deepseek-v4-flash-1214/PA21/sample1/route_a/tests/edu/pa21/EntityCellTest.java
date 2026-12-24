package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class EntityCellTest
{
  private Pa21Factory factory;
  private EntityCell cell;

  @BeforeEach
  public void setUp()
  {
    factory = Pa21Factory.eINSTANCE;
    cell = factory.createEntityCell();
  }

  @Test
  public void setentityIntoEmptyCellReturnsNullAndSetsOwner()
  {
    Gem gem = factory.createGem();

    Entity previous = cell.setentity(gem);

    assertNull(previous);
    assertSame(gem, cell.getEntity());
    assertSame(cell, gem.getOwner());
  }

  @Test
  public void setentityReplacesOldEntityAndClearsOldOwner()
  {
    Gem oldGem = factory.createGem();
    ExtraLife extraLife = factory.createExtraLife();
    cell.setEntity(oldGem);

    Entity previous = cell.setentity(extraLife);

    assertSame(oldGem, previous);
    assertSame(extraLife, cell.getEntity());
    assertSame(cell, extraLife.getOwner());
    assertNull(oldGem.getOwner());
  }

  @Test
  public void setentityNullReturnsOldEntityAndClearsOwner()
  {
    Mine mine = factory.createMine();
    cell.setEntity(mine);

    Entity previous = cell.setentity(null);

    assertSame(mine, previous);
    assertNull(cell.getEntity());
    assertNull(mine.getOwner());
  }

  @Test
  public void setentityWithSameEntityReturnsItWithoutReplacement()
  {
    Gem gem = factory.createGem();
    cell.setEntity(gem);

    Entity previous = cell.setentity(gem);

    assertSame(gem, previous);
    assertSame(gem, cell.getEntity());
    assertSame(cell, gem.getOwner());
  }
}
