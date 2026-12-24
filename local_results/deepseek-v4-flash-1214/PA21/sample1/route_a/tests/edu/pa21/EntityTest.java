package edu.pa21;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class EntityTest
{
  private Pa21Factory factory;
  private Gem gem;
  private EntityCell cell;

  @BeforeEach
  public void setUp()
  {
    factory = Pa21Factory.eINSTANCE;
    gem = factory.createGem();
    cell = factory.createEntityCell();
    cell.setEntity(gem);
  }

  @Test
  public void setownerToCurrentOwnerReturnsThatOwnerAndKeepsAssociation()
  {
    EntityCell previous = gem.setowner(cell);

    assertSame(cell, previous);
    assertSame(cell, gem.getOwner());
    assertSame(gem, cell.getEntity());
  }

  @Test
  public void setownerNullReturnsPreviousOwnerAndClearsOwnerAssociation()
  {
    EntityCell previous = gem.setowner(null);

    assertSame(cell, previous);
    assertNull(gem.getOwner());
    assertNull(cell.getEntity());
  }

  @Test
  public void setownerPreservesOtherEntityState()
  {
    Mine mine = factory.createMine();
    EntityCell otherCell = factory.createEntityCell();
    otherCell.setEntity(mine);

    gem.setowner(null);

    assertSame(otherCell, mine.getOwner());
    assertSame(mine, otherCell.getEntity());
  }
}
