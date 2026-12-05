describe('MovePilot testing environment', () => {

  it('should execute Jasmine tests', () => {
    expect(true).toBeTrue();
  });

  it('should perform basic assertions', () => {
    expect(2 + 2).toBe(4);
  });

  it('should compare objects correctly', () => {
    const user = {
      email: 'admin@movepilot.com',
      roles: ['ROLE_ADMIN']
    };

    expect(user).toEqual({
      email: 'admin@movepilot.com',
      roles: ['ROLE_ADMIN']
    });
  });
});